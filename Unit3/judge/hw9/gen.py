import random
tags=dict()
totalNum=0
tagNum=3
tagPerson=8
articleNum=40
def buildKn(f) :
    x=totalNum
    print("ln %d"%(x),file=f)
    for i in range(x) :
        print("%d "%(i),end='',file=f)
    print('',file=f)
    for i in range(x) :
        print("%d "%(i),end='',file=f)
    print('',file=f)
    for i in range(x) :
        print("18 ",end='',file=f)
    print('',file=f)
    for i in range(1, x, 1):
        for j in range(1, i+1, 1):
            print("%d "%(random.randint(0, 100)),end='',file=f)
        print('',file=f)
def buildSeperate(f) :
    x=totalNum
    print("ln %d"%(x),file=f)
    for i in range(x) :
        print("%d "%(i),end='',file=f)
    print('',file=f)
    for i in range(x) :
        print("%d "%(i),end='',file=f)
    print('',file=f)
    for i in range(x) :
        print("18 ",end='',file=f)
    print('',file=f)
    for i in range(1, x, 1):
        for j in range(1, i+1, 1):
            print("0 ",end='',file=f)
        print('',file=f)
def buildRand(f) :
    x=totalNum
    print("ln %d"%(x),file=f)
    for i in range(x) :
        print("%d "%(i),end='',file=f)
    print('',file=f)
    for i in range(x) :
        print("%d "%(i),end='',file=f)
    print('',file=f)
    for i in range(x) :
        print("18 ",end='',file=f)
    print('',file=f)
    for i in range(1, x, 1):
        for j in range(1, i+1, 1):
            print("%d "%(random.randint(0,3)),end='',file=f)
        print('',file=f)
def addP(f):
    id=2*random.randint(1,1000)%totalNum
    print("ap %d %d %d"%(id,id,id%200+1),file=f)
def addR(f):
    id1=random.randint(1,1000)%totalNum
    id2=random.randint(1,1000)%totalNum
    print("ar %d %d %d"%(id1,id2,(id1+id2)%3+1),file=f)
def modR(f):
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagPerson
    print("mr %d %d %d"%(id1,id2,((-1)**(random.randint(1,1000)%2))*((id1+id2)%3+1)),file=f)
def addT(f):
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagNum
    print("at %d %d"%(id1,id2),file=f)
def delT(f):
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagNum
    print("at %d %d"%(id1,id2),file=f)
def addTT(f):
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagPerson
    id3=random.randint(1,1000)%tagNum
    print("att %d %d %d"%(id1,id2,id3),file=f)
def delTT(f):
    id1=2*random.randint(1,1000)%tagPerson
    id2=2*random.randint(1,1000)%tagPerson
    id3=3*random.randint(1,1000)%tagNum
    print("dft %d %d %d"%(id1,id2,id3),file=f)
def coaA(f) :
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagNum
    print("coa %d %d %d"%(id1,id2,id2),file=f)
def doaA(f) :
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagNum
    print("doa %d %d %d"%(id1,id2,id2),file=f)
def caA(f) :
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagNum
    id3=random.randint(1,1000)%articleNum
    print("ca %d %d %d %d"%(id1,id2,id3,id3),file=f)
def daA(f) :
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagNum
    id3=random.randint(1,1000)%articleNum
    print("da %d %d %d"%(id1,id2,id3),file=f)
def foaA(f) :
    id1=random.randint(1,1000)%tagPerson
    id2=random.randint(1,1000)%tagNum
    print("foa %d %d"%(id1,id2),file=f)

def querys(f) :
    print("qv %d %d"%(random.randint(0,tagPerson),random.randint(0,tagPerson)),file=f)
    print("qci %d %d"%(random.randint(0,tagPerson),random.randint(0,tagPerson)),file=f)
    print("qsp %d %d"%(random.randint(0,tagPerson),random.randint(0,tagPerson)),file=f)
    print("qtav %d %d"%(random.randint(0,tagPerson),random.randint(0,tagPerson)),file=f)
    print("qts",file=f)
    print("qcs",file=f)
    print("qba %d"%(random.randint(0,tagPerson)),file=f)
    print("qbc %d"%(random.randint(0,tagNum)),file=f)
    print("qtvs %d %d"%(random.randint(0,tagPerson),random.randint(0,tagNum)),file=f)
    print("qra %d"%(random.randint(0,tagPerson)),file=f)

def qtvs(f) :
    print("qtvs %d %d"%(random.randint(0,tagPerson),random.randint(0,tagNum)),file=f)

with open("stdin.txt","w") as f:
    totalNum=100
    buildRand(f)
    #buildKn(f)
    for i in range(500):
        match i%8:
            case 0:
                addR(f)
            case 1:
                modR(f)
            case 2:
                addP(f)
            case 3:
                querys(f)
            case 4:
                addT(f)
            case 5:
                delT(f)
            case 6:
                addTT(f)
            case 7:
                delTT(f)
        if (i % 2) :
            qtvs(f)
