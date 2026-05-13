from colorfulPrint import ColorfulPrint

class Req:
    def __init__(self, eles):
        self.id = int(eles[0])
        self.prior = int(eles[2])
        self.ff = eles[4]
        self.tf = eles[6]
        self.ed = -1
    def getId(self):
        return self.id
    def getPrior(self):
        return self.prior
    def getFromFloor(self):
        return self.ff
    def getToFloor(self):
        return self.tf
    def getElevatorId(self):
        return self.ed
    def setFromFloor(self, ff):
        self.ff = ff
    def setElevatorId(self, ed):
        self.ed = ed


class Sche:
    def __init__(self, eles):
        self.ed = int(eles[2]) - 1
        self.tf = eles[4]
        self.sp = float(eles[3])

    def getElevatorId(self):
        return self.ed
    def getToFloor(self):
        return self.tf
    def getSpeed(self):
        return self.sp


class Update:
    def __init__(self, eles):
        self.ea = int(eles[2]) - 1
        self.eb = int(eles[3]) - 1
        self.fl = eles[4]

    def getElevatorAId(self):
        return self.ea
    def getElevatorBId(self):
        return self.eb
    def getFloor(self):
        return self.fl


STATE_OPEN = 0
STATE_CLOSE = 1
MAX_FLOOR = 11
MIN_FLOOR = 1
MAX_NUM = 6
MIN_NUM = 0

reqDic = {}
scheDic = {}
floors = []
states = []
passengers = []
towers = []
lastMoveTime = []
lastOpenTime = []
lastOpTime = []
flag = [0]

#hw6
isSche = []
scheFloor = []
speed = []
needOpTime = []
scheBeTime = []
scheMoves = []
scheAccept = []
scheCount = []
reNum = []

# hw7
isUpdate = []
twin = []
transferFloor = []
updateTime = []
upDic = {}
updating = []
updateMove = []
maxFloor = []
minFloor = []


speedSet = [0.2, 0.3, 0.4, 0.5]

def printError(msg, l = 0):
    if l == 0:
        msg = ' ***** ' + msg + ' ***** '
    else:
        msg = ' ***** ' + msg + ' IN LINE: ' + str(l) + ' ***** '
    ColorfulPrint.colorfulPrint(msg, ColorfulPrint.MODE_BOLD, ColorfulPrint.COLOR_RED)
    flag[0] = 0

def initElevator():
    reqDic.clear()
    scheDic.clear()
    floors.clear()
    states.clear()
    passengers.clear()
    towers.clear()
    lastMoveTime.clear()
    lastOpenTime.clear()
    lastOpTime.clear()
    upDic.clear()
    maxFloor.clear()
    minFloor.clear()
    isUpdate.clear()
    updateTime.clear()
    flag[0] = 0
    for i in range(6):
        floors.append(5)
        states.append(STATE_CLOSE)
        passengers.append([])
        towers.append(i + 1)
        lastMoveTime.append(-10.0)
        lastOpenTime.append(-10.0)
        speed.append(0.4)
        isSche.append(0)
        scheFloor.append(0)
        needOpTime.append(0.4)
        scheBeTime.append(-10.0)
        scheAccept.append(0)
        scheMoves.append(0)
        scheCount.append(0)
        reNum.append(0)
        isUpdate.append(0)
        updating.append(0)
        updateMove.append(0)
        maxFloor.append(11)
        minFloor.append(1)
        updateTime.append(-1.0)
        twin.append(0)
        transferFloor.append(0)
    lastOpTime.append(-1.0)

def processInput():
    with open('stdin.txt', 'r') as f:
        tot = f.readlines()
        for ele in tot:
            ele = ele.replace('\n', '')
            index = ele.index(']')
            ele = ele[index + 1:]
            eles = ele.split('-')
            if eles[0] != 'SCHE' and eles[0] != 'UPDATE':
                req = Req(eles)
                reqDic[req.getId()] = req

def checkOutput():
    initElevator()
    processInput()
    flag[0] = 1
    with open('stdout.txt', 'r') as f:
        tot = f.readlines()
        count = 1
        for line in tot:
            process(line, count)
            count += 1
    if len(reqDic) != 0:
        printError('SOME REQUESTS ARE NOT SATIFIED!')
        print(reqDic)
    if len(upDic) != 0:
        printError('SOME UPDATE ARE NOT SATIFIED!')
    for i in range(6):
        if scheCount[i] != 0:
            printError('SOME SCHE ARE NOT SATIFIED!')
    for i in range(6):
        if len(passengers[i]) != 0:
            printError('SOMEONE IS TRAPPED IN ELEVATOR! ELEVATOR ID: ' + str(i + 1))
        if states[i] != STATE_CLOSE:
            printError('ELEVATOR IS NOT CLOSE! ELEVATOR ID: ' + str(i + 1))
    if flag[0] == 1:
        ColorfulPrint.colorfulPrint(' ===== OUTPUT ACCEPTED ===== ', ColorfulPrint.MODE_BOLD, ColorfulPrint.COLOR_GREEN)
        return True
    else:
        printError('WRONG ANSWER!')
        return False

def process(read, lineNum):
    read = read.replace('\n', '')
    index = read.index(']')
    opTime = float(read[1:index - 1])
    read = read[index + 1:]
    eles = read.split('-')

    if opTime < lastOpTime[0]:
        printError('INCORRECT OUTPUT ORDER!', lineNum)
    lastOpTime[0] = opTime

    if eles[0] == 'ARRIVE':
        index = int(eles[2]) - 1
        if not 0 <= index <= 5:
            printError('UNKNOW ELEVATOR ID!', lineNum)
            return
        if states[index] != STATE_CLOSE:
            printError('MOVE WHEN DORR IS OPEN!', lineNum)
        if opTime - lastMoveTime[index] < speed[index] - 0.00001:
            printError('MOVE TOO FAST!', lineNum)
        lastMoveTime[index] = opTime
        floor = getFloor(eles[1], lineNum)
        if floor > MAX_FLOOR or floor < MIN_FLOOR:
            printError('ELEVATOR ON A NON-EXISTENT FLOOR!', lineNum)
        if floor > maxFloor[index] or floor < minFloor[index]:
            printError('ELEVATOR ON AN UNREACHEABLE FLOOR!', lineNum)
        if isUpdate[index] == 1:
            if floor == floors[twin[index]]:
                printError('ELEVATOR CRASH!', lineNum)
        if floors[index] - floor != 1 and floors[index] - floor != -1:
            printError('ILLEGAL ELEVATOR MOVEMENT!', lineNum)
        floors[index] = floor
        if scheAccept[index] == 1:
            if scheMoves[index] >= 2:
                printError('MOVE TOO MUCH BEFORE SCHE BEGIN!', lineNum)
            scheMoves[index] = scheMoves[index] + 1
        if updating[index] == 1:
            printError('UPDATING CANNOT MOVE!', lineNum)
        if updating[index]:
            updateMove[index] += 1

    elif eles[0] == 'OPEN':
        index = int(eles[2]) - 1
        if not 0 <= index <= 5:
            printError('UNKNOW ELEVATOR ID!', lineNum)
            return
        if states[index] != STATE_CLOSE:
            printError('ELEVATOR ALREADY OPEN!', lineNum)
        states[index] = STATE_OPEN
        lastOpenTime[index] = opTime
        floor = getFloor(eles[1], lineNum)
        if floors[index] != floor:
            printError('ELEVATOR UNMATCHED FLOOR!', lineNum)
        if isSche[index] == 1:
            if scheFloor[index] != eles[1]:
                printError('SCHE OPEN WRONG FLOOR!', lineNum)
        if updating[index] == 1:
            printError('UPDATING CANNOT OPEN!', lineNum)


    elif eles[0] == 'CLOSE':
        index = int(eles[2]) - 1
        lastMoveTime[index] = opTime
        if not 0 <= index <= 5:
            printError('UNKNOW ELEVATOR ID!', lineNum)
            return
        if states[index] != STATE_OPEN:
            printError('ELEVATOR ALREADY CLOSE!', lineNum)
        states[index] = STATE_CLOSE
        if floors[index] != getFloor(eles[1], lineNum):
            printError('ELEVATOR UNMATCH FLOOR!', lineNum)
        if opTime - lastOpenTime[index] < needOpTime[index] - 0.00001:
            printError('CLOSE TOO FAST!', lineNum)
        if updating[index] == 1:
            printError('UPDATING CANNOT CLOSE!', lineNum)

    elif eles[0] == 'IN':
        index = int(eles[3]) - 1
        passengerIndex = int(eles[1])
        if not 0 <= index <= 5:
            printError('UNKNOW ELEVATOR ID!', lineNum)
            return
        if states[index] != STATE_OPEN:
            printError('PASSENGER CAN\'T IN!', lineNum)
        passengers[index].append(passengerIndex)
        req = reqDic.get(passengerIndex)
        if req == None:
            printError('PASSENGER NOT EXIST!', lineNum)
        else:
            if req.getFromFloor() != eles[2]:
                printError('IN MESSAGE UNMATCH REQUEST!', lineNum)
            if req.getElevatorId() != index:
                printError('PASSENGER IN WRONG ELEVATOR!', lineNum)
        if len(passengers[index]) > MAX_NUM:
            printError('ELEVATOR OVERLOAD!', lineNum)
        if floors[index] != getFloor(eles[2], lineNum):
            printError('ELEVATOR UNMATCHED FLOOR!', lineNum)
        if isSche[index] == 1:
            printError('SCHE PASSENGER IN!', lineNum)
        reNum[index] -= 1

    elif eles[0] == 'OUT':
        index = int(eles[4]) - 1
        passengerIndex = int(eles[2])
        if not 0 <= index <= 5:
            printError('UNKNOW ELEVATOR ID!', lineNum)
            return
        if states[index] != STATE_OPEN:
            printError('PASSENGER CAN\'T OUT!', lineNum)
        if passengerIndex not in passengers[index]:
            printError('PASSENGER NOT IN ELEVATOR!', lineNum)
        else:
            passengers[index].remove(passengerIndex)
        req = reqDic.get(passengerIndex)
        if req == None:
            printError('PASSENGER NOT EXIST!', lineNum)
        elif eles[1] == 'S':
            if req.getToFloor() != eles[3]:
                printError('OUT MESSAGE UNMATCH REQUEST!', lineNum)
            reqDic.pop(passengerIndex)
        elif eles[1] == 'F':
            req.setFromFloor(eles[3])
            req.setElevatorId(-1)
        else:
            printError('UNKNOW OUT FORMAT!', lineNum)

    elif eles[0] == 'SCHE':
        index = int(eles[2]) - 1
        if not 0 <= index <= 5:
            printError('UNKNOWN ELEVATOR ID!', lineNum)
            return
        if eles[1] == 'ACCEPT':
            if not float(eles[3]) in speedSet:
                printError('SETTING SPEED ERROR!', lineNum)
            toFloor = getFloor(eles[4], lineNum)
            if toFloor > 9 or toFloor < 3:
                printError('SCHE TOFLOOR OUT OF RANGE!', lineNum)
            sche = Sche(eles)
            scheDic[index] = sche
            scheMoves[index] = 0
            scheAccept[index] = 1
            scheCount[index] += 1
        elif eles[1] == 'BEGIN':
            scheAccept[index] = 0
            if states[index] != STATE_CLOSE or isSche[index] == 1:
                printError('SCHE CANNOT START!', lineNum)
            scheBeTime[index] = opTime
            isSche[index] = 1
            needOpTime[index] = 1.0
            sche = scheDic[index]
            if sche == None:
                printError('SCHE NOT EXIST!', lineNum)
            else:
                speed[index] = sche.getSpeed()
                scheFloor[index] = sche.getToFloor()
            lastMoveTime[index] = opTime
            for req in reqDic.values():
                if req.getElevatorId() == index:
                    req.setElevatorId(-1)
        elif eles[1] == 'END':
            if states[index] != STATE_CLOSE:
                printError('SCHE END ERROR!', lineNum)
            if isSche[index] == 0:
                printError('SCHE DID NOT BEGIN!', lineNum)
            if opTime - scheBeTime[index] > 6 + 0.00001:
                printError('SCHE TIME IS OVER-EXCEEDED!', lineNum)
            if passengers[index]:
                printError('SCHE END REMAIN PASSENGER!', lineNum)
            speed[index] = 0.4
            isSche[index] = 0
            needOpTime[index] = 0.4
            scheCount[index] -= 1
            scheDic.pop(index)

    elif eles[0] == 'RECEIVE':
        index = int(eles[2]) - 1
        if isSche[index] == 1:
            printError('SCHE CAN\'T RECEIVE!', lineNum)
        if updating[index] == 1:
            printError('UPDATE CANNOT RECEIVE!', lineNum)
        passengerIndex = int(eles[1])
        req = reqDic.get(passengerIndex)
        if req == None:
            printError('PASSENGER NOT EXIST!', lineNum)
        else:
            if req.getElevatorId() != -1:
                error = 'PASSENGER ' + str(passengerIndex) + ' CAN\'T BE RECEIVED BY ELEVATOR ' + str(index + 1) + ' !'
                printError(error, lineNum)
            req.setElevatorId(index)
        if reNum[index] == 0 and len(passengers[index]) == 0 and floors[index] != transferFloor[index]:
            lastMoveTime[index] = opTime
        reNum[index] += 1

    elif eles[0] == 'UPDATE':
        indexA = int(eles[2]) - 1
        indexB = int(eles[3]) - 1
        if not 0 <= indexA <= 5:
            printError('UNKNOWN ELEVATOR ID!', lineNum)
            return
        if not 0 <= indexB <= 5:
            printError('UNKNOWN ELEVATOR ID!', lineNum)
            return
        if eles[1] == 'ACCEPT':
            updateTime[indexA] = opTime
            updateTime[indexB] = opTime
            floor = getFloor(eles[4], lineNum)
            transferFloor[indexA] = floor
            transferFloor[indexB] = floor
            twin[indexA] = indexB
            twin[indexB] = indexA
            update = Update(eles)
            upDic[indexA * 10 + indexB] = update
        elif eles[1] == 'BEGIN':
            updating[indexA] = 1
            updating[indexB] = 1
            needOpTime[indexA] = 1
            needOpTime[indexB] = 1
            if twin[indexA] != indexB or twin[indexB] != indexA:
                printError('WRONG ELEVATOR UPDATE!', lineNum)
            if updateMove[indexA] > 2 or updateMove[indexB] > 2:
                printError('MOVE TOO MANY BEFORE UPDATE!', lineNum)
            if states[indexA] == STATE_OPEN:
                printError('ELEVATOR ' + str(indexA + 1) + 'UPDATE OPEN!', lineNum)
            if states[indexB] == STATE_OPEN:
                printError('ELEVATOR ' + str(indexB + 1) + 'UPDATE OPEN!', lineNum)
            if len(passengers[indexA]) > 0:
                printError('ELEVATOR ' + str(indexA + 1) + 'UPDATE PASSENGER IN!', lineNum)
            if len(passengers[indexB]) > 0:
                printError('ELEVATOR ' + str(indexB + 1) + 'UPDATE PASSENGER IN!', lineNum)
            for req in reqDic.values():
                if req.getElevatorId() == indexA or req.getElevatorId() == indexB:
                    req.setElevatorId(-1)
        elif eles[1] == 'END':
            needOpTime[indexA] = 0.4
            needOpTime[indexB] = 0.4
            updating[indexA] = 0
            updating[indexB] = 0
            if opTime - updateTime[indexA] > 6 + 0.00001:
                printError('UPDATE TOO MUCH TIME!', lineNum)
            isUpdate[indexA] = 1
            isUpdate[indexB] = 1
            minFloor[indexA] = transferFloor[indexA]
            maxFloor[indexB] = transferFloor[indexB]
            floors[indexA] = transferFloor[indexA] + 1
            floors[indexB] = transferFloor[indexB] - 1
            speed[indexA] = 0.2
            speed[indexB] = 0.2
            upDic.pop(indexA * 10 + indexB)
            lastMoveTime[indexA] = opTime
            lastMoveTime[indexB] = opTime
        else:
            printError('UNKNOW UPDATE BEHAVE!', lineNum)



    else:
        printError('UNKNOW OPTION!', lineNum)

def getFloor(floor, lineNum):
    if floor[0] == 'B':
        return 5 - int(floor[1])
    elif floor[0] == 'F':
        return 4 + int(floor[1])
    else:
        printError('UNKNOW FLOOR!', lineNum)


if __name__ == "__main__":
    checkOutput()