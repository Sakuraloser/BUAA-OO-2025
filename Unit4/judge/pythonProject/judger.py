#coding=gbk
import os
import random
import re
import subprocess
import sys
from datetime import datetime, timedelta
from colorfulPrint import ColorfulPrint

testNum = 1
useMaker = True
flag = True

class Book:
    def __init__(self, category, serial, copy_id):
        self.category = category
        self.serial = serial
        self.copy_id = copy_id
        if copy_id < 10:
            self.full_id = f"{category}-{serial}-0{copy_id}"
        else:
            self.full_id = f"{category}-{serial}-{copy_id}"
        self.isbn = f"{category}-{serial}"
        self.current_location = "bs"
        self.history = [(datetime.min, "bs")]
        self.reserved_for = None
        self.reserved_until = None

    def move(self, new_location, date, student_id=None):
        if new_location == self.current_location:
            return False

        if new_location != 'bs' and new_location != 'bro' and new_location != 'ao':
            self.history.append((date, 'user'))
        else:
            self.history.append((date, new_location))

        self.current_location = new_location

        return True


class User:
    def __init__(self, student_id):
        self.student_id = student_id
        self.books = []
        self.ordered_book = None
        self.active_order = None


class LibraryValidator:
    def __init__(self):
        self.books = {}
        self.books_by_isbn = {}
        self.users = {}
        self.current_date = None
        self.is_open = False
        self.operations = []
        self.all_ops = []
        with open('stdin_origin.txt', 'r') as f:
            self.lines = f.readlines()
        self.optime = []
        self._parse_input()
        self._record_op()
        self.input = 0
        with open("stdin_actual.txt", "w") as _:
            pass
        with open('stdout.txt', 'w') as _:
            pass
        self.sa = open('stdin_actual.txt', 'a')
        self.f = open('stdout.txt', 'a')

    def _parse_input(self):
        n = int(self.lines[0].strip())
        idx = 1

        # 解析图书信息
        for _ in range(n):
            parts = self.lines[idx].strip().split()
            isbn = parts[0]
            copies = int(parts[1])
            category, serial = isbn.split('-')

            if isbn not in self.books_by_isbn:
                self.books_by_isbn[isbn] = []

            for copy_id in range(1, copies + 1):
                if copy_id < 10:
                    full_id = f"{isbn}-0{copy_id}"
                else :
                    full_id = f"{isbn}-{copy_id}"
                book = Book(category, serial, copy_id)
                self.books[full_id] = book
                self.books_by_isbn[isbn].append(book)

            idx += 1

        self.all_ops = self.lines[n + 1:]

    def _record_op(self):
        for op in self.all_ops:
            # 解析日期和操作类型
            date_match = re.match(r'\[(.*?)\]', op)
            if not date_match:
                continue
            date_str = date_match.group(1)
            date = datetime.strptime(date_str, "%Y-%m-%d")
            action = op.split('] ')[1]

            # 处理 OPEN/CLOSE
            if "OPEN" in action:
                self.optime.append(date)

    def _prepare_pipes(self):
        """准备进程间通信管道"""
        self.java_process = subprocess.Popen(
            ['java', '-jar', 'code.jar'],
            stdin=subprocess.PIPE,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True,
            bufsize=1,
            universal_newlines=True
        )

    def run(self):
        self._prepare_pipes()

        n = int(self.lines[0].strip())
        idX = 0

        for _ in range(n+1):
            self.java_process.stdin.write(self.lines[idX])
            self.sa.write(self.lines[idX])
            idX += 1
        self.java_process.stdin.flush()

        self.input = n+1

        while True:
            if self.input == len(self.lines):
                break
            input_line = self.lines[self.input]
            self.input += 1

            self.sa.write(input_line)

            self.java_process.stdin.write(input_line)
            self.java_process.stdin.flush()

            output = self.java_process.stdout.readline()
            self.f.write(output)

            self._process_command(input_line.rstrip('\n'), output.rstrip('\n'))

        self.sa.close()
        self.f.close()
        self.java_process.stdin.close()

    def _process_command(self, input, output):

        date_match = re.search(r'\[(.*?)\]', input)
        if not date_match:
            return
        date_str = date_match.group(1)
        current_date = datetime.strptime(date_str, "%Y-%m-%d")
        action = input.split('] ')[1].strip()

        if "borrowed" in action:
            self._validate_borrow(input, output)
        elif "returned" in action:
            self._validate_return(input, output)
        elif "ordered" in action:
            self._validate_order(input, output)
        elif "picked" in action:
            self._validate_pick(input, output)
        elif "queried" in action:
            self._validate_query(input, output)
        elif "OPEN" in action:
            self._validate_open(input, output)
        elif "CLOSE" in action:
            self._validate_close(output)

    def _validate_borrow(self, input_line, output_line):
        """借阅操作全字段一致性验证"""
        # 解析输入字段
        input_date_str = re.search(r'\[(.*?)\]', input_line).group(1)
        input_action = input_line.split('] ')[1].strip()
        input_parts = input_action.split()
        input_sid = input_parts[0]
        input_isbn = input_parts[2]  # 注意：输入是ISBN号(如B-0000)
        input_category = input_isbn.split('-')[0]

        # 解析输出字段
        output_date_str = re.search(r'\[(.*?)\]', output_line).group(1)
        output_status = "accept" if "[accept]" in output_line else "reject"
        output_action = output_line.split('] ')[2].strip()  # 取后半部分操作描述
        output_parts = output_action.split()

        # --- 基础格式验证 ---
        # 1. 验证日期一致性
        if input_date_str != output_date_str:
            self._log_error(f"日期不匹配 输入:{input_date_str} 输出:{output_date_str}", self.input)

        # 2. 验证操作类型一致性
        if "borrowed" not in output_action:
            self._log_error(f"操作类型错误 预期:borrowed 实际:{output_parts[0]}", self.input)

        # 3. 验证用户ID一致性
        output_sid = output_parts[0]
        if input_sid != output_sid:
            self._log_error(f"用户ID不匹配 输入:{input_sid} 输出:{output_sid}", self.input)

        # --- 业务规则验证 ---
        if output_status == "accept":
            # 接受时需要验证副本号
            output_book_id = output_parts[2]
            # 4. 验证ISBN前缀一致性
            if not output_book_id.startswith(input_isbn):
                self._log_error(f"ISBN不匹配 输入:{input_isbn} 输出:{output_book_id}", self.input)

            # 5. 验证副本存在性
            if output_book_id not in self.books.keys():
                self._log_error(f"无效副本号: {output_book_id}", self.input)

            # 6. 验证副本状态
            elif self.books[output_book_id].current_location != "bs":
                self._log_error(f"副本未在书架: {output_book_id}", self.input)

        else:
            # 拒绝时需要验证ISBN一致性
            output_isbn = output_parts[2]
            if input_isbn != output_isbn:
                self._log_error(f"ISBN不匹配 输入:{input_isbn} 输出:{output_isbn}", self.input)

        # --- 业务逻辑验证 ---
        available_books = [
            b for b in self.books_by_isbn.get(input_isbn, [])
            if b.current_location == "bs"
        ]

        # 规则验证核心逻辑
        expected_accept = True
        if input_category == "A":
            expected_accept = False
        elif not available_books:
            expected_accept = False
        elif input_category == "B" and any(
                b.category == "B" for b in self.users.get(input_sid, User(input_sid)).books
        ):
            expected_accept = False
        elif input_category == "C" and any(
                b.isbn == input_isbn for b in self.users.get(input_sid, User(input_sid)).books
        ):
            expected_accept = False

        # 验证最终状态
        if (output_status == "accept") != expected_accept:
            self._log_error(f"状态错误 预期:{'accept' if expected_accept else 'reject'} 实际:{output_status}", self.input)

        # --- 状态更新 ---
        if expected_accept and (output_status == "accept"):
            # 选择第一个可用副本(按初始化顺序)
            output_book_id = output_parts[2]
            book = self.books.get(output_book_id)
            if book.current_location != 'bs':
                self._log_error(f"书本不在书架", self.input)
            book.move(input_sid, datetime.strptime(input_date_str, "%Y-%m-%d"))
            self.users.setdefault(input_sid, User(input_sid)).books.append(book)
            self._add_return(datetime.strptime(input_date_str, "%Y-%m-%d"), input_sid, output_book_id)

    def _validate_return(self, input_line, output_line):
        """验证还书操作"""
        # 解析输入
        input_date_str = re.search(r'\[(.*?)\]', input_line).group(1)
        input_action = input_line.split('] ')[1].strip()
        input_parts = input_action.split()
        input_sid = input_parts[0]
        input_book_id = input_parts[2]

        # 解析输出
        output_date_str = re.search(r'\[(.*?)\]', output_line).group(1)
        output_status = "accept" if "[accept]" in output_line else "reject"
        output_book_id = output_line.split()[-1]

        # --- 基础验证 ---
        if input_date_str != output_date_str:
            self._log_error(f"日期不匹配 输入:{input_date_str} 输出:{output_date_str}", self.input)
        if output_status != "accept":
            self._log_error("还书操作必须成功")
        if input_book_id != output_book_id:
            self._log_error(f"副本号不匹配 输入:{input_book_id} 输出:{output_book_id}", self.input)

        # --- 业务规则验证 ---
        user = self.users.get(input_sid)
        book = self.books.get(input_book_id)
        is_valid = (
                user is not None and
                book is not None and
                book.current_location == input_sid
        )

        # 状态更新
        if is_valid:
            book.move("bro", datetime.strptime(input_date_str, "%Y-%m-%d"))
            user.books.remove(book)

    def _validate_order(self, input_line, output_line):
        """验证预约操作"""
        # 解析输入
        input_date_str = re.search(r'\[(.*?)\]', input_line).group(1)
        input_action = input_line.split('] ')[1].strip()
        input_parts = input_action.split()
        input_sid = input_parts[0]
        input_isbn = input_parts[2]
        category = input_isbn.split('-')[0]

        # 解析输出
        output_date_str = re.search(r'\[(.*?)\]', output_line).group(1)
        output_status = "accept" if "[accept]" in output_line else "reject"
        output_isbn = output_line.split()[-1]

        # --- 基础验证 ---
        if input_date_str != output_date_str:
            self._log_error(f"日期不匹配 输入:{input_date_str} 输出:{output_date_str}", self.input)
        if input_isbn != output_isbn:
            self._log_error(f"ISBN不匹配 输入:{input_isbn} 输出:{output_isbn}", self.input)

        # --- 业务规则验证 ---
        self.users.setdefault(input_sid, User(input_sid))
        user = self.users.get(input_sid)
        reject_reasons = []

        # 规则检查
        if category == "A":
            reject_reasons.append("A类书籍不可预约")
        elif user.ordered_book:
            reject_reasons.append("已有未取预约")
        elif category == "B" and any(b.category == "B" for b in user.books):
            reject_reasons.append("已持有B类书")
        elif category == "C" and any(b.isbn == input_isbn for b in user.books):
            reject_reasons.append("已持有同ISBN C类书")

        expected_accept = len(reject_reasons) == 0

        # 验证输出状态
        if ("accept" in output_line) != expected_accept:
            self._log_error(f"状态错误 预期:{expected_accept} 实际:{output_status}", self.input)

        # 更新状态
        if expected_accept:
            user.ordered_book = input_isbn
            self._add_pick(datetime.strptime(input_date_str, "%Y-%m-%d"), input_sid, input_isbn)

    def _validate_pick(self, input_line, output_line):
        """验证取书操作"""
        # 解析输入
        input_date_str = re.search(r'\[(.*?)\]', input_line).group(1)
        input_action = input_line.split('] ')[1].strip()
        input_parts = input_action.split()
        input_sid = input_parts[0]
        input_isbn = input_parts[2]

        # 解析输出
        output_status = "accept" if "[accept]" in output_line else "reject"
        output_book_id = output_line.split()[-1] if output_status == "accept" else None

        # --- 业务规则验证 ---
        user = self.users.get(input_sid)
        reserved_books = [
            b for b in self.books.values()
            if b.reserved_for == input_sid
            and b.isbn == input_isbn
        ]

        is_valid = False
        if reserved_books:
            target_book = reserved_books[0]
            category = target_book.category

            # 2. 检查借阅限制
            if category == "B":
                # B类限制：当前无B类书
                current_b_books = [b for b in user.books if b.category == "B"]
                is_valid = len(current_b_books) == 0
            elif category == "C":
                # C类限制：无同ISBN书
                current_c_books = [b for b in user.books if b.isbn == input_isbn]
                is_valid = len(current_c_books) == 0
            else:
                # A类不可借阅（理论上不会进入此处）
                is_valid = False

        # 验证输出
        if output_status != ("accept" if is_valid else "reject"):
            self._log_error(f"状态错误 预期:{is_valid} 实际:{output_status}", self.input)
        elif is_valid and reserved_books[0].full_id != output_book_id:
            self._log_error(f"副本号不匹配 预期:{reserved_books[0].full_id} 实际:{output_book_id}", self.input)

        # 更新状态
        if is_valid:
            book = reserved_books[0]
            book.move(input_sid, datetime.strptime(input_date_str, "%Y-%m-%d"))
            user.books.append(book)
            book.reserved_for = None
            book.reserved_until = None
            user.ordered_book = None
            self._add_return(datetime.strptime(input_date_str, "%Y-%m-%d"), input_sid, output_book_id)

    def _validate_open(self, input, output):
        self.is_open = True
        move_num = int(output.split()[0])
        for _ in range(move_num):
            move = self.java_process.stdout.readline()
            self.f.write(move)
            if not move:
                self._log_error("移动记录数量不足", self.input)
                break
            self._validate_move(move.rstrip('\n'))
        input_date_str = re.search(r'\[(.*?)\]', input).group(1)
        date = datetime.strptime(input_date_str, "%Y-%m-%d")
        for book in self.books.values():
            if book.reserved_until is not None and book.reserved_until < date:
                self._log_error("EXCEED_LIMIT BOOK", self.input)
                break

    def _validate_close(self, output):
        self.is_open = False
        move_num = int(output.split()[0])
        for _ in range(move_num):
            move = self.java_process.stdout.readline()
            self.f.write(move)
            if not move:
                self._log_error("移动记录数量不足", self.input)
                break
            self._validate_move(move.rstrip('\n'))

    def _validate_move(self, output_line):
        """验证整理移动操作"""
        # 解析输出
        match = re.match(
            r'\[(.*?)\] move (\S+) from (\S+) to (\S+)( for (\S+))?',
            output_line
        )
        if not match:
            self._log_error(f"移动指令格式错误: {output_line}", self.input)
            return False

        # 提取指令要素
        date_str, book_id, from_loc, to_loc, _, reserved_user = match.groups()
        move_date = datetime.strptime(date_str, "%Y-%m-%d")

        # --- 规则检查 ---
        book = self.books.get(book_id)
        is_valid = True

        # 基础规则
        if from_loc == to_loc:
            is_valid = False
        if to_loc == "ao" and not reserved_user:
            is_valid = False
        if to_loc != "ao" and reserved_user:
            is_valid = False
        if from_loc == "ao" and not self.is_open and move_date < book.reserved_until.replace(hour=0, minute=0):
            is_valid = False
        if from_loc == "ao" and self.is_open and move_date <= book.reserved_until:
            is_valid = False

        if book and book.current_location != from_loc:
            is_valid = False

        if is_valid and to_loc == "ao":
            # 检查用户预约状态
            user = self.users.get(reserved_user)
            if not user or user.ordered_book != book.isbn:
                is_valid = False

            # 检查保留期限设置
            if self.is_open:  # 开馆后整理
                reserved_until = move_date.replace(hour=23, minute=59) + timedelta(days=4)
            else:  # 闭馆后整理
                reserved_until = move_date.replace(hour=23, minute=59) + timedelta(days=5)

            # 更新书籍保留信息
            book.reserved_for = reserved_user
            book.reserved_until = reserved_until

        # 验证输出状态
        if is_valid:
            book.move(to_loc, move_date)
            if from_loc == 'ao':
                user = self.users.get(book.reserved_for)
                user.ordered_book = None
                book.reserved_until = None
                book.reserved_for = None

    def _validate_query(self, input_line, output_line):
        """处理查询操作的多行输出验证"""
        # 解析输入
        input_date_str = re.search(r'\[(.*?)\]', input_line).group(1)
        input_book_id = input_line.split()[-1]

        # 获取书籍对象
        book = self.books.get(input_book_id)
        if not book:
            self._log_error(f"查询失败：书籍{input_book_id}不存在", self.input)
            return

        # 验证头行格式
        header_pattern = r'\[(\d{4}-\d{2}-\d{2})\] (\S+) moving trace: (\d+)'
        header_match = re.match(header_pattern, output_line)
        if not header_match:
            self._log_error(f"头行格式错误: {output_line}", self.input)
            return

        # 解析头行数据
        output_date, output_book_id, trace_count = header_match.groups()
        expected_trace_count = len(book.history) - 1  # 历史记录条目数=移动次数

        # --- 头行验证 ---
        if input_date_str != output_date:
            self._log_error(f"日期不匹配 输入:{input_date_str} 输出:{output_date}", self.input)
        if input_book_id != output_book_id:
            self._log_error(f"书籍ID不匹配 输入:{input_book_id} 输出:{output_book_id}", self.input)
        if int(trace_count) != expected_trace_count:
            self._log_error(f"轨迹数量错误 预期:{expected_trace_count} 实际:{trace_count}", self.input)

        # --- 读取移动记录 ---
        trace_lines = []
        for _ in range(int(trace_count)):
            line = self.java_process.stdout.readline()
            self.f.write(line)
            line = line.strip()
            if not line:
                self._log_error("移动记录数量不足", self.input)
                break
            trace_lines.append(line)

        # --- 验证移动记录 ---
        for idx, actual_line in enumerate(trace_lines):
            # 生成预期记录
            if idx >= len(book.history)-1:
                self._log_error(f"多余移动记录: {actual_line}", self.input)
                continue

            from_date, from_loc = book.history[idx]
            to_date, to_loc = book.history[idx+1]

            # 拆分实际记录字段
            actual_parts = re.match(
                r'(\d+) \[(\d{4}-\d{2}-\d{2})\] from (\S+) to (\S+)',
                actual_line
            )
            if not actual_parts:
                self._log_error(f"记录格式错误: {actual_line}", self.input)
                continue

            # 字段级验证
            seq_num, actual_date, actual_from, actual_to = actual_parts.groups()
            if int(seq_num) != idx+1:
                self._log_error(f"序号错误 预期:{idx+1} 实际:{seq_num}", self.input)
            if actual_date != to_date.strftime('%Y-%m-%d'):
                self._log_error(f"记录日期错误 预期:{to_date.strftime('%Y-%m-%d')} 实际:{actual_date}", self.input)
            if actual_from != from_loc:
                self._log_error(f"起点错误 预期:{from_loc} 实际:{actual_from}", self.input)
            if actual_to != to_loc:
                self._log_error(f"终点错误 预期:{to_loc} 实际:{actual_to}", self.input)

    def _log_error(self, message, line):
        """统一错误日志格式"""
        ColorfulPrint.colorfulPrint(
            f"[ERR] {message} {line}",
            ColorfulPrint.MODE_BOLD,
            ColorfulPrint.COLOR_RED
        )
        global flag
        flag = False

    def _add_return(self, date, user_id, book_id):
        return_date = random.choice(self.optime)
        while return_date < date:
            return_date = random.choice(self.optime)
        cmd = f"[{return_date.strftime('%Y-%m-%d')}] {user_id} returned {book_id}\n"
        self._insert_lines(return_date, cmd)

    def _add_pick(self, date, user_id, book_isbn):
        for _ in range(2):
            pick_date = random.choice(self.optime)
            while pick_date < date:
                pick_date = random.choice(self.optime)
            cmd = f"[{pick_date.strftime('%Y-%m-%d')}] {user_id} picked {book_isbn}\n"
            self._insert_lines(pick_date, cmd)

    def _insert_lines(self, cmd_date, cmd):
        n = 0
        while n < len(self.lines):
            line = self.lines[n]
            n+=1
            date_match = re.match(r'\[(.*?)\]', line)
            if not date_match:
                continue
            date_str = date_match.group(1)
            date = datetime.strptime(date_str, "%Y-%m-%d")
            if date == cmd_date:
                if 'CLOSE' in line:
                    self.lines.insert(n, cmd)
                    break
                else:
                    insert = random.randint(0, 10)
                    if insert >= 7:
                        self.lines.insert(n+1, cmd)
                        break



if __name__ == "__main__":
    if useMaker:
        for _ in range(testNum):
            os.system('python generate.py > stdin_origin.txt')
            validator = LibraryValidator()
            validator.run()
            if not flag:
                ColorfulPrint.colorfulPrint(
                    f"WA",
                    ColorfulPrint.MODE_BOLD,
                    ColorfulPrint.COLOR_RED
                )
                break
            else:
                ColorfulPrint.colorfulPrint(
                    f"AC",
                    ColorfulPrint.MODE_BOLD,
                    ColorfulPrint.COLOR_GREEN
                )
    else:
        validator = LibraryValidator()
        validator.run()
        if not flag:
            ColorfulPrint.colorfulPrint(
                f"WA",
                ColorfulPrint.MODE_BOLD,
                ColorfulPrint.COLOR_RED
            )
        else:
            ColorfulPrint.colorfulPrint(
                f"AC",
                ColorfulPrint.MODE_BOLD,
                ColorfulPrint.COLOR_GREEN
            )