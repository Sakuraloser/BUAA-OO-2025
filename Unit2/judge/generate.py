import random

MAX_INT = (1 << 31) - 1
MAX_FLOOR = 11
MAX_Building = 6
id_dict = {}

scheTime = []
for i in range(7):
    scheTime.append(-8.0)

noUpdate = [1, 2, 3, 4, 5, 6]


def get_id():
    id = random.randint(1, MAX_INT)
    while (id_dict.get(id) == False):
        id = random.randint(1, MAX_INT)
    id_dict[id] = True
    return id


def get_priority():
    priority = random.randint(1, 100)
    return priority

def get_time_gap():
    chance = random.randint(0, MAX_INT) % 100
    if (chance < 5):
        return 10
    elif (chance >= 95):
        return 5
    elif (chance >= 5 and chance < 15 or chance >= 85 and chance < 95):
        return random.uniform(1.0, 5.0)
    else:
        return random.uniform(0, 1.0)


def get_building():
    building = random.randint(0, MAX_INT) % MAX_Building + 1
    return building


def get_floor():
    floor = random.randint(0, MAX_INT) % MAX_FLOOR + 1
    if floor < 5:
        floor = "B" + str(5 - floor)
    else:
        floor = "F" + str(floor - 4)
    return floor

def get_limitfloor():
    SCEfloorSet = ['B2', 'B1', 'F1', 'F2', 'F3', 'F4', 'F5']
    SCEfloor = random.choice(SCEfloorSet)
    return SCEfloor

def get_speed():
    speedSet = [0.2,0.3,0.4,0.5]
    speed = random.choice(speedSet)
    return speed

def generatePerson(time):
    id = str(get_id())
    priority = str(get_priority())
    from_floor = str(get_floor())
    to_floor = str(get_floor())
    while (to_floor == from_floor):
        to_floor = str(get_floor())
    print('[' + str(format(time,
                           '.1f')) + ']' + id + '-PRI-' + priority + '-FROM-' + from_floor + '-TO-' + to_floor)

def generateSameTime(time):
    n = random.randint(0, MAX_INT) % 20
    while n > 0:
        generatePerson(time)
        n -= 1

def generateMiniTime(time):
    n = random.randint(0, MAX_INT) % 50
    while n > 0:
        time += random.random()
        generatePerson(time)
        n -= 1
    return time
def generateSche(time):
    building = str(get_building())
    if time - scheTime[int(building)] > 6 and int(building) in noUpdate:
        scheTime[int(building)] = time
        speed = str(get_speed())
        floor = str(get_limitfloor())
        print('[' + str(format(time, '.1f')) + ']SCHE-' + building + '-' + speed + '-' + floor)

def generateScheTime(time):
    for i in (1, 6):
        if time - scheTime[i] > 6 and i in noUpdate:
            scheTime[i] = time
            speed = str(get_speed())
            floor = str(get_limitfloor())
            print('[' + str(format(time, '.1f')) + ']SCHE-' + str(i) + '-' + speed + '-' + floor)

def generateUpdate(time):
    if not noUpdate:
        return time
    el1 = random.choice(noUpdate)
    el2 = random.choice(noUpdate)
    while el2 == el1:
        el2 = random.choice(noUpdate)
    noUpdate.remove(el1)
    noUpdate.remove(el2)
    if time - scheTime[el1] < 8 or time - scheTime[el2] < 8:
        while time - scheTime[el1] < 8 or time - scheTime[el2] < 8:
            generatePerson(time)
            time += get_time_gap()
    print('[' + str(format(time, '.1f')) + ']UPDATE-' + str(el1) + '-' + str(el2) + '-' + get_limitfloor())
    return time


def generate(num):
    time = 1.0
    save = 0
    for i in range(num):
        time += get_time_gap()
        if (time >= 50):
            break
        mark = random.randint(0, 10)
        if (mark >= 6):
            select = random.randint(0, 100)
            if select <= 30:
                generatePerson(time)
            elif select <= 60:
                generateSameTime(time)
            else:
                time = generateMiniTime(time)
        elif mark >= 4:
            select = random.randint(0, 5)
            if select == 0:
                generateScheTime(time)
            else:
                generateSche(time)
        else:
            time = generateUpdate(time)
        save = time
    generateSche(save)



# main()
num = 13
generate(num)