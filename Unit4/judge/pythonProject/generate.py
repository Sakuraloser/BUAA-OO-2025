#coding=gbk
import random
from datetime import datetime, timedelta


def generate_large_library_data():

    book_num = 1000  # 图书种类数量1000-1200
    student_num = 1000
    day_num = 360
    day_op_num = random.randint(0, 100)

    books = []
    categories = ['A', 'B', 'C']

    print(book_num)  # 输出图书种类数

    # 生成图书信息
    for i in range(book_num):
        category = random.choice(categories)
        serial = f"{i:04d}"  # 使用递增序号确保唯一性
        copies = random.randint(1, 6)
        book_info = f"{category}-{serial} {copies}"
        books.append(book_info)
        print(book_info)  # 直接输出每本图书信息

    # 生成操作记录
    operations = []
    students = [f"23{_}" for _ in range(student_num)]  # 200个学生

    # 生成日期范围（2025年全年）
    start_date = datetime(2025, 1, 1)
    end_date = datetime(2025, 12, 31)
    current_date = start_date

    # 预生成所有可能的操作日期（约100天有活动）
    active_dates = []
    for _ in range(day_num):
        current_date += timedelta(days=random.randint(1, 8))
        if current_date > end_date:
            break
        active_dates.append(current_date)

    # 生成操作记录
    for date in active_dates:
        date_str = date.strftime("[%Y-%m-%d]")
        operations.append(f"{date_str} OPEN")

        # 每天生成50-200条操作记录
        for _ in range(day_op_num):
            op_type = random.choices(
                ['queried', 'borrowed', 'ordered'],
                weights=[2, 3, 3],  # 查询操作更频繁
                k=1
            )[0]

            student = random.choice(students)
            book = random.choice(books)
            isbn = book.split()[0]
            copies = int(book.split()[1])

            if op_type in ['queried']:
                copy_num = random.randint(1, copies)
                book_id = f"{isbn}-{copy_num:02d}"
            else:
                book_id = isbn

            operations.append(f"{date_str} {student} {op_type} {book_id}")

        operations.append(f"{date_str} CLOSE")

    # 输出操作记录
    for op in operations:
        print(op)


if __name__ == "__main__":
    generate_large_library_data()