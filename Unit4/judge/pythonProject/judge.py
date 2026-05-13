#coding=gbk
import os
import re
from datetime import datetime, timedelta
from colorfulPrint import ColorfulPrint


class Book:
    def __init__(self, category, serial, copy_id):
        self.category = category
        self.serial = serial
        self.copy_id = copy_id
        self.full_id = f"{category}-{serial}-{copy_id}"
        self.isbn = f"{category}-{serial}"
        self.current_location = "bs"
        self.history = [(datetime.min, "bs")]
        self.reserved_for = None
        self.reserved_until = None

    def move(self, new_location, date, student_id=None):
        if new_location == self.current_location:
            return False

        self.history.append((date, new_location))
        self.current_location = new_location

        if new_location == "ao":
            self.reserved_for = student_id
            if date.hour == 0:  # 闭馆后整理
                self.reserved_until = date.replace(hour=23, minute=59) + timedelta(days=5)
            else:  # 开馆后整理
                self.reserved_until = date.replace(hour=23, minute=59) + timedelta(days=4)
        elif new_location != "ao":
            self.reserved_for = None
            self.reserved_until = None

        return True


class User:
    def __init__(self, student_id):
        self.student_id = student_id
        self.borrowed_book = None
        self.ordered_book = None
        self.active_order = None


class LibraryValidator:
    def __init__(self, input_file="stdin.txt"):
        self.books = {}
        self.books_by_isbn = {}
        self.users = {}
        self.current_date = None
        self.is_open = False
        self.operations = []
        self._parse_input(input_file)

    def _parse_input(self, input_file):
        try:
            with open(input_file, 'r') as f:
                lines = f.readlines()
        except FileNotFoundError:
            ColorfulPrint.colorfulPrint(f"Error: Input file '{input_file}' not found",
                                        ColorfulPrint.MODE_BOLD,
                                        ColorfulPrint.COLOR_RED)
            exit(1)

        n = int(lines[0].strip())
        idx = 1

        # 解析图书信息
        for _ in range(n):
            parts = lines[idx].strip().split()
            isbn = parts[0]
            copies = int(parts[1])
            category, serial = isbn.split('-')

            if isbn not in self.books_by_isbn:
                self.books_by_isbn[isbn] = []

            for copy_id in range(1, copies + 1):
                full_id = f"{isbn}-{copy_id}"
                book = Book(category, serial, copy_id)
                self.books[full_id] = book
                self.books_by_isbn[isbn].append(book)

            idx += 1

        # 解析操作序列
        while idx < len(lines) and lines[idx].strip() != "":
            line = lines[idx].strip()
            if line.endswith("OPEN") or line.endswith("CLOSE"):
                date_str = line.split(']')[0][1:]
                op_type = line.split(']')[1].strip()
                self.operations.append((date_str, op_type, None, None, None))
            else:
                match = re.match(r'\[([^\]]+)\] (\d+) (\w+) ([^\s]+)', line)
                if match:
                    date_str, student_id, action, book_ref = match.groups()
                    self.operations.append((date_str, action, student_id, book_ref, line))
            idx += 1

    def validate(self, output_lines):
        op_idx = 0
        output_idx = 0
        valid = True

        while op_idx < len(self.operations) and output_idx < len(output_lines):
            date_str, op_type, student_id, book_ref, original_line = self.operations[op_idx]
            self.current_date = datetime.strptime(date_str, "%Y-%m-%d")

            if op_type in ["OPEN", "CLOSE"]:
                # 验证整理输出
                if output_idx >= len(output_lines):
                    self._print_error(f"Missing {op_type} output for {date_str}", "MISSING")
                    valid = False
                    break

                try:
                    move_count = int(output_lines[output_idx].strip())
                except ValueError:
                    self._print_error(f"Invalid move count for {op_type} on {date_str}", "FORMAT")
                    valid = False
                    op_idx += 1
                    continue

                output_idx += 1

                for i in range(move_count):
                    if output_idx >= len(output_lines):
                        self._print_error(f"Missing move operation {i + 1} for {op_type} on {date_str}", "MISSING")
                        valid = False
                        break

                    if not self._validate_move(output_lines[output_idx].strip(), date_str, op_type == "OPEN"):
                        valid = False

                    output_idx += 1

                self.is_open = (op_type == "OPEN")
                op_idx += 1
            else:
                expected = self._get_expected_output(date_str, op_type, student_id, book_ref)

                if output_idx >= len(output_lines):
                    self._print_error(f"Missing output for: {original_line}", "MISSING")
                    valid = False
                    op_idx += 1
                    continue

                if not self._compare_output(output_lines[output_idx].strip(), expected, op_type):
                    valid = False

                output_idx += 1
                op_idx += 1

        if output_idx < len(output_lines):
            self._print_error(f"Extra output: {output_lines[output_idx]}", "EXTRA")
            valid = False

        if op_idx < len(self.operations):
            self._print_error(f"Unprocessed operation: {self.operations[op_idx][4]}", "UNPROCESSED")
            valid = False

        if valid:
            ColorfulPrint.colorfulPrint("Validation successful!", ColorfulPrint.MODE_BOLD, ColorfulPrint.COLOR_GREEN)
        return valid

    def _print_error(self, message, error_type):
        colors = {
            "MISSING": ColorfulPrint.COLOR_YELLOW,
            "FORMAT": ColorfulPrint.COLOR_PINK,
            "EXTRA": ColorfulPrint.COLOR_CYAN,
            "UNPROCESSED": ColorfulPrint.COLOR_BLUE,
            "DEFAULT": ColorfulPrint.COLOR_RED
        }
        color = colors.get(error_type, colors["DEFAULT"])
        ColorfulPrint.colorfulPrint(f"[{error_type}] {message}", ColorfulPrint.MODE_BOLD, color)

    def _validate_move(self, move_line, date_str, is_open):
        pattern = r'\[([^\]]+)\] move ([^\s]+) from (\w+) to (\w+)(?: for (\d+))?'
        match = re.match(pattern, move_line)
        if not match:
            self._print_error(f"Invalid move format: {move_line}", "FORMAT")
            return False

        m_date, book_id, from_loc, to_loc, for_student = match.groups()

        if m_date != date_str:
            self._print_error(f"Date mismatch in move: {move_line}", "FORMAT")
            return False

        if book_id not in self.books:
            self._print_error(f"Unknown book: {book_id}", "CONTENT")
            return False

        book = self.books[book_id]

        if from_loc != book.current_location:
            self._print_error(f"Invalid from location in move: {move_line}", "CONTENT")
            return False

        if from_loc == to_loc:
            self._print_error(f"Same from/to in move: {move_line}", "LOGIC")
            return False

        if to_loc == "ao" and not for_student:
            self._print_error(f"Missing student for ao move: {move_line}", "FORMAT")
            return False

        if to_loc == "ao":
            if for_student not in self.users:
                self._print_error(f"Unknown student: {for_student}", "CONTENT")
                return False
            user = self.users[for_student]
            if not user.active_order or user.active_order != book.isbn:
                self._print_error(f"Invalid reservation: {move_line}", "LOGIC")
                return False

        if is_open and from_loc == "bro":
            self._print_error(f"Books in bro after OPEN: {move_line}", "LOGIC")
            return False

        if is_open and from_loc == "ao" and book.reserved_until and book.reserved_until < self.current_date:
            self._print_error(f"Expired book in ao after OPEN: {move_line}", "LOGIC")
            return False

        book.move(to_loc, self.current_date, for_student)
        return True

    def _get_expected_output(self, date_str, op_type, student_id, book_ref):
        if op_type == "queried":
            book = self.books.get(book_ref)
            if not book:
                return None

            trace = [f"{i} [{t.strftime('%Y-%m-%d')}] from {loc1} to {loc2}"
                     for i, ((t, loc1), (_, loc2)) in enumerate(zip(book.history[:-1], book.history[1:]), 1)]

            return f"[{date_str}] {book_ref} moving trace: {len(trace)}\n" + "\n".join(trace)

        elif op_type == "borrowed":
            isbn = book_ref
            category = isbn.split('-')[0]

            if category == "A":
                return f"[{date_str}] [reject] {student_id} borrowed {isbn}"

            available = [b for b in self.books_by_isbn.get(isbn, [])
                         if b.current_location == "bs"]

            if not available:
                return f"[{date_str}] [reject] {student_id} borrowed {isbn}"

            user = self.users.get(student_id, User(student_id))
            self.users[student_id] = user

            if len(user.borrowed_books) >= 3:
                return f"[{date_str}] [reject] {student_id} borrowed {isbn}"

            book = available[0]
            book.move("user", self.current_date)
            user.borrowed_books.append(book)
            return f"[{date_str}] [accept] {student_id} borrowed {book.full_id}"

        # 其他操作处理...
        return None

    def _compare_output(self, actual, expected, op_type):
        if expected is None:
            self._print_error(f"No expected output for operation", "LOGIC")
            return False

        if op_type == "queried":
            actual_lines = actual.split('\n')
            expected_lines = expected.split('\n')

            if len(actual_lines) != len(expected_lines):
                self._print_error(f"Trace line count mismatch", "CONTENT")
                return False

            for a, e in zip(actual_lines, expected_lines):
                if a.strip() != e.strip():
                    self._print_error(f"Trace content mismatch\nExpected: {e}\nActual: {a}", "CONTENT")
                    return False
            return True

        if actual.strip() != expected.strip():
            self._print_error(f"Output mismatch\nExpected: {expected}\nActual: {actual}", "CONTENT")
            return False

        return True


if __name__ == "__main__":
    cmd = 'python generate.py > stdin.txt'
    os.system(cmd)
    cmd = 'java -jar code.jar < stdin.txt > stdout.txt'
    os.system(cmd)
    # 从stdin.txt读取输出内容
    with open("stdin.txt", 'r') as f:
        input_content = f.read()

    with open("stdout.txt", 'r') as f:
        output_content = f.read().splitlines()

    validator = LibraryValidator()
    validator.validate(output_content)