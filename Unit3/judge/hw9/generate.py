'''
Copyright (C) 2022 BUAA
Author: Hyggge, <czh20020503@buaa.edu.com>

You can use this program to generate test data, which can be used in homework9 of BUAA-OO
'''


import random
import sys
import names

instr_list = ['ap', 'ar', 'mr', 'at', 'dt', 'att', 'dft', 'qv', 'qts', 'qci', 'qtav', 'qba',
              'coa', 'doa', 'ca', 'da', 'foa', 'qsp', 'qbc', 'qra', 'qtvs', 'qcs',
              'am', 'arem', 'afm', 'aem', 'sm', 'sei', 'dce', 'qsv', 'qrm', 'qp', 'qm']
person_id_set = set()
tag_id_set = set()
account_id_set = set()
article_id_set = set()
person_tag_set = {}
link_map = {}
tag_map = {}
person_account_map = {}
account_follower_map = {}
value = {}

message_id_set = set()
emoji_id_set = set()\



def get_unexist_id(id_set) :
    id = random.randint(-2147483648, 2147483647)
    while (id in id_set) :
        id = random.randint(-2147483648, 2147483647)
    return str(id)

def get_exist_id(id_set) :
    id = random.choice(list(id_set))
    return str(id)

def get_name() :
    name = names.get_first_name()
    while (len(name) > 10) :
        name = names.get_first_name()
    return name

def get_age() :
    age = random.randint(0, 200)
    return str(age)

def get_value() :
    value = random.randint(1, 200)
    return str(value)

def get_instr() :
    instr = random.choice(instr_list)
    if (instr == 'ap') :
        return add_person(instr)
    elif (instr == 'ar') :
        return add_relation(instr)
    elif (instr == 'mr') :
        return modify_relation(instr)
    elif (instr == 'at') :
        return add_tag(instr)
    elif (instr == 'dt') :
        return del_tag(instr)
    elif (instr == 'att') :
        return add_to_tag(instr)
    elif (instr == 'dft') :
        return del_from_tag(instr)
    elif (instr == 'qv') :
        return query_value(instr)
    elif (instr == 'qci') :
        return query_circle(instr)
    elif (instr == 'qts') :
        return instr
    elif (instr == 'qtav') :
        return query_tag_age_var(instr)
    elif (instr == 'qba') :
        return query_best_acquaintance(instr)
    elif (instr == 'coa') :
        return create_official_account(instr)
    elif (instr == 'doa') :
        return delete_official_account(instr)
    elif (instr == 'ca') :
        return contribute_article(instr)
    elif (instr == 'foa') :
        return follow_official_account(instr)
    elif (instr == 'qsp') :
        return query_shortest_path(instr)
    elif (instr == 'qbc') :
        return query_best_contributor(instr)
    elif (instr == 'qra') :
        return query_received_articles(instr)
    elif (instr == 'qtvs') :
        return query_tag_value_sum(instr)
    elif (instr == 'qcs') :
        return instr
    elif (instr == 'am') :
        return add_message(instr)
    elif (instr == 'arem') :
        return add_red_envelope_message(instr)
    elif (instr == 'afm') :
        return add_forward_message(instr)
    elif (instr == 'aem') :
        return add_emoji_message(instr)
    elif (instr == 'sm') :
        return send_message(instr)
    elif (instr == 'sei') :
        return store_emoji_id(instr)
    elif (instr == 'dce') :
        return delete_cold_emoji(instr)
    elif (instr == 'qsv') :
        return query_social_value(instr)
    elif (instr == 'qrm') :
        return query_received_messages(instr)
    elif (instr == 'qp') :
        return query_popularity(instr)
    elif (instr == 'qm') :
        return query_money(instr)
def add_person(instr) :
    prob = random.uniform(0, 1)
    id = get_unexist_id(person_id_set)
    if (prob < 0.4) :
        if (person_id_set) :
            id = get_exist_id(person_id_set)
    else :
        id = get_unexist_id(person_id_set)
        person_id_set.add(id)
        link_map[id] = []
        person_tag_set[id] = []
        person_account_map[id] = set()
    return instr + " " + id + " " + get_name() + " " + get_age()

def add_relation(instr) :
    prob = random.uniform(0, 1)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    v = get_value()\

    if (prob < 0.2) :
        id1 = get_unexist_id(person_id_set)
        id2 = str(random.randint(-2147483648, 2147483647))
    elif (prob < 0.4) :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
        id2 = get_unexist_id(person_id_set)
    elif (prob < 0.6) :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
            id2 = id1
    else :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            if (len(link_map[id1]) + 1 < len(person_id_set)) :
                while (id2 in link_map[id1]) :
                    id2 = get_exist_id(person_id_set)
                link_map[id1].append(id2)
                link_map[id2].append(id1)
                value[(id1, id2)] = v
                value[(id2, id1)] = v
    return instr + " " + id1 + " " + id2 + " " + v

def modify_relation(instr) :
    prob = random.uniform(0, 1)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    v = get_value()
    if (prob < 0.2) :
        id1 = get_unexist_id(person_id_set)
        id2 = str(random.randint(-2147483648, 2147483647))
    elif (prob < 0.4):
        if (person_id_set):
            id1 = get_exist_id(person_id_set)
        id2 = get_unexist_id(person_id_set)
    elif (prob < 0.6):
        if (person_id_set):
            id1 = get_exist_id(person_id_set)
            if (link_map[id1]) :
                id2 = random.choice(link_map[id1])
                if (prob < 0.8 and id2 != id1) :
                    v = str(- int(value[(id1, id2)]) - 1)
                    link_map[id1].remove(id2)
                    link_map[id2].remove(id1)
                else :
                    value[(id1, id2)] = str(int(value[(id1, id2)]) + int(v))
                    value[(id2, id1)] = str(int(value[(id2, id1)]) + int(v))
            else:
                id2 = id1
    return instr + " " + id1 + " " + id2 + " " + v


def add_tag(instr) :
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    tag_id = 0
    if (prob < 0.2) :
        tag_id = str(random.randint(0, 30))
    elif (prob < 0.4) :
        if (person_id_set) :
            person_id = get_exist_id(person_id_set)
            if (person_tag_set[person_id]) :
                tag_id = get_exist_id(person_tag_set[person_id])
    else :
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            tag_id = get_unexist_id(person_tag_set[person_id])
            person_tag_set[person_id].append(tag_id)
    return instr + " " + person_id + " " + str(tag_id)

def del_tag(instr) :
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    tag_id = '0'
    if (prob < 0.2):
        tag_id = str(random.randint(0, 30))
    elif (prob < 0.4):
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            tag_id = get_unexist_id(person_tag_set[person_id])
    else:
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (person_tag_set[person_id]) :
                tag_id = get_exist_id(person_tag_set[person_id])
                person_tag_set[person_id].remove(tag_id)
    return instr + " " + person_id + " " + str(tag_id)

def add_to_tag(instr) :
    prob = random.uniform(0, 1)
    tag_id = 0
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    if (prob < 0.2) :
        tag_id = str(random.randint(0, 30))
    elif (prob < 0.3) :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
        tag_id = str(random.randint(0, 30))
    elif (prob < 0.4) :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
            id2 = id1
        tag_id = str(random.randint(0, 30))
    elif (prob < 0.6) :
        if (len(person_id_set) > 1) :
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            while id1 == id2:
                id2 = get_exist_id(person_id_set)
            if (person_tag_set[id2]) :
                tag_id = get_unexist_id(person_tag_set[id2])
    elif (prob < 0.7) :
        if (len(person_id_set) > 1) :
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            while id1 == id2:
                id2 = get_exist_id(person_id_set)
            if (person_tag_set[id2]):
                tag_id = get_exist_id(person_tag_set[id2])
    else :
        if (len(person_id_set) > 1) :
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            if (len(link_map[id2]) > 1):
                while id1 == id2 and id1 not in link_map[id2]:
                    id1 = get_exist_id(person_id_set)
            if (person_tag_set[id2]):
                tag_id = get_exist_id(person_tag_set[id2])
    return instr + " " + id1 + " " + id2 + " " + str(tag_id)

def del_from_tag(instr) :
    prob = random.uniform(0, 1)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    tag_id = '0'
    if (prob < 0.2) :
        tag_id = str(random.randint(0, 30))
    elif (prob < 0.4) :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
        tag_id = str(random.randint(0, 30))
    elif (prob < 0.6) :
        if (len(person_id_set) > 1):
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            while id1 == id2:
                id2 = get_exist_id(person_id_set)
            tag_id = get_unexist_id(person_tag_set[id2])
    else :
        if (len(person_id_set) > 1):
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            while id1 == id2:
                id2 = get_exist_id(person_id_set)
            if (person_tag_set[id2]):
                tag_id = get_exist_id(person_tag_set[id2])

    return instr + " " + id1 + " " + id2 + " " + str(tag_id)

def query_value(instr) :
    prob = random.uniform(0, 1)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    if (prob < 0.2) :
        id1 = get_unexist_id(person_id_set)
        id2 = str(random.randint(-2147483648, 2147483647))
    elif (prob < 0.4) :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
        id2 = get_unexist_id(person_id_set)
    elif (prob < 0.6) :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            if (len(link_map[id1]) + 1 < len(person_id_set)) :
                while (id2 in link_map[id1]) :
                    id2 = get_exist_id(person_id_set)
    else :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
            if (link_map[id1]) :
                id2 = random.choice(link_map[id1])
            else :
                id2 = id1
    return instr + " " + id1 + " " + id2

def query_circle(instr) :
    prob = random.uniform(0, 1)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    if (prob < 0.2) :
        id1 = get_unexist_id(person_id_set)
        id2 = str(random.randint(-2147483648, 2147483647))
    elif (prob < 0.4) :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
        id2 = get_unexist_id(person_id_set)
    else :
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
    return instr + " " + id1 + " " + id2

def query_tag_age_var(instr) :
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    tag_id = '0'
    if (prob < 0.2) :
        tag_id = random.randint(0, 30)
    elif (prob < 0.4) :
        if (person_id_set) :
            person_id = get_exist_id(person_id_set)
            tag_id = get_unexist_id(person_tag_set[person_id])
    else :
        if (person_id_set) :
            person_id = get_exist_id(person_id_set)
            if (person_tag_set[person_id]) :
                tag_id = get_exist_id(person_tag_set[person_id])
    return instr + ' ' + person_id + ' ' + str(tag_id)

def query_best_acquaintance(instr) :
    prob = random.uniform(0, 1)
    id = get_unexist_id(person_id_set)
    if (prob >= 0.4) :
        if (person_id_set) :
            id = get_exist_id(person_id_set)

    return instr + ' ' + id
def load_network(instr) :
    n = random.randint(1, 10)
    id = []
    name = []
    age = []
    link = {}
    for i in range(n):
        id.append(get_unexist_id(person_id_set))
        person_id_set.add(id[i])
        link_map[id[i]] = []
        person_tag_set[id[i]] = []
        person_tag_set[id[i]] = []
        person_account_map[id[i]] = set()
        name.append(get_name())
        age.append(get_age())

    re = instr + ' ' + str(n) + '\n'
    for i in range(n - 1):
        link[i] = []
        for j in range(i + 1):
            prob = random.uniform(0, 1)
            value = get_value()
            if (prob < 0.5) :
                value = '0'
            link[i].append(value)
    for i in range(n):
        re += id[i] + " "
    re += '\n'
    for i in range(n):
        re += name[i] + " "
    re += '\n'
    for i in range(n):
        re += age[i] + " "

    for i in range(n - 1):
        re += '\n'
        for j in range(i + 1):
            re += link[i][j] + " "

    return re

def create_official_account(instr):
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    account_id = get_unexist_id(account_id_set)
    if (prob < 0.2) :
        None
    elif (prob < 0.4) :
        if (person_id_set) :
            person_id = get_exist_id(person_id_set)
        if (account_id_set) :
            account_id = get_exist_id(account_id_set)
    else :
        if (person_id_set) :
            person_id = get_exist_id(person_id_set)
            account_id_set.add(account_id)
            person_account_map[person_id].add(account_id)
            account_follower_map[account_id] = set()
            account_follower_map[account_id].add(person_id)
    return instr + " " + person_id + " " + account_id + " " + get_name()


def delete_official_account(instr):
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    account_id = get_unexist_id(account_id_set)
    if (prob < 0.2):
        None
    elif (prob < 0.4):
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
    elif (prob < 0.6) :
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (account_id_set) :
                account_id = get_exist_id(account_id_set)
                while len(account_id_set) > len(person_account_map[person_id]) and account_id in person_account_map[person_id]:
                    account_id = get_exist_id(account_id_set)
    else :
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (person_account_map[person_id]) :
                account_id = get_exist_id(person_account_map[person_id])
                account_id_set.remove(account_id)
                person_account_map[person_id].remove(account_id)
    return  instr + " " + person_id + " " + account_id

def contribute_article(instr):
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    account_id = get_unexist_id(account_id_set)
    article_id = get_unexist_id(article_id_set)
    if (prob < 0.1):
        None
    elif (prob < 0.3):
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
    elif (prob < 0.5) :
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (account_id_set) :
                account_id = get_exist_id(account_id_set)
                if (article_id_set) :
                    article_id = get_exist_id(article_id_set)
    elif (prob < 0.7) :
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (account_id_set) :
                account_id = get_exist_id(account_id_set)
                while len(person_id_set) > len(account_follower_map[account_id]) and person_id in account_follower_map[account_id]:
                    person_id = get_exist_id(person_id_set)
    else :
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (account_id_set) :
                account_id = get_exist_id(account_id_set)
                if (article_id_set) :
                    article_id = get_exist_id(article_id_set)
                    person_id = get_exist_id(account_follower_map[account_id])
    return instr + " " + person_id + " " + account_id + " " + article_id

def delete_article(instr) :
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    account_id = get_unexist_id(account_id_set)
    article_id = get_unexist_id(article_id_set)
    if (prob < 0.1):
        None
    elif (prob < 0.3):
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
    elif (prob < 0.5):
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (account_id_set):
                account_id = get_exist_id(account_id_set)
    elif (prob < 0.7):
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (account_id_set):
                account_id = get_exist_id(account_id_set)
                if (article_id_set):
                    article_id = get_exist_id(article_id_set)
                    while len(person_id_set) > len(account_follower_map[account_id]) and person_id in account_follower_map[account_id]:
                        person_id = get_exist_id(person_id_set)
    else :
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (account_id_set) :
                account_id = get_exist_id(account_id_set)
                if (article_id_set) :
                    article_id = get_exist_id(article_id_set)
                    person_id = get_exist_id(account_follower_map[account_id])
    return instr + " " + person_id + " " + account_id + " " + article_id

def follow_official_account(instr):
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    account_id = get_unexist_id(account_id_set)
    if (prob < 0.1):
        None
    elif (prob < 0.3):
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
    elif (prob < 0.5):
        if (account_id_set) :
            account_id = get_exist_id(account_id_set)
            if (account_follower_map[account_id]) :
                person_id = get_exist_id(account_follower_map[account_id])
    else:
        if (account_id_set):
            account_id = get_exist_id(account_id_set)
            person_id = get_unexist_id(account_follower_map[account_id])
    return instr + " " + person_id + " " + account_id

def query_shortest_path(instr):
    prob = random.uniform(0, 1)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    if prob < 0.2:
        None
    elif prob < 0.3:
        if len(person_id_set) >= 2:
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            while id1 == id2:
                id2 = get_exist_id(person_id_set)
    else:
        if (person_id_set) :
            id1 = get_exist_id(person_id_set)
            id2 = get_exist_id(person_id_set)
            if len(person_id_set) >= 2 :
                while len(link_map[id1]) > 0 and id2 not in link_map[id1]:
                    id2 = get_exist_id(person_id_set)
    return instr + " " + id1 + " " + id2

def query_best_contributor(instr):
    account_id = get_unexist_id(account_id_set)
    prob = random.uniform(0, 1)
    if (prob < 0.4) :
        None
    else :
        if (account_id_set) :
            account_id = get_exist_id(account_id_set)
    return instr + " " + account_id

def query_received_articles(instr):
    person_id = get_unexist_id(person_id_set)
    if (person_id_set):
        person_id = get_exist_id(person_id_set)
    return instr + " " + person_id

def query_tag_value_sum(instr):
    prob = random.uniform(0, 1)
    person_id = get_unexist_id(person_id_set)
    account_id = get_unexist_id(account_id_set)
    if (prob < 0.2):
        None
    elif (prob < 0.4):
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
    else :
        if (person_id_set):
            person_id = get_exist_id(person_id_set)
            if (account_id_set) :
                account_id = get_exist_id(account_id_set)
    return instr + " " + person_id + " " + account_id

def add_message(instr):
    prob = random.uniform(0, 1)
    type = random.choice((0,1))
    message_id = get_unexist_id(message_id_set)
    socialValue = random.randint(0, 200)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    if (person_id_set):
        id1 = get_exist_id(person_id_set)
        id2 = get_exist_id(person_id_set)
    if (prob < 0.3):
        if (message_id_set) :
            message_id = get_exist_id(message_id_set)
    else:
        if (type == 0):
            if (prob < 0.4):
                id2 = id1
            elif (prob < 0.6):
                while (id1 in link_map.keys() and id2 in link_map[id1] and len(person_id_set) > len(link_map[id1])):
                    id2 = get_exist_id(person_id_set)
            else :
                if (id1 in link_map.keys() and link_map[id1]):
                    id2 = get_exist_id(link_map[id1])
                    if (id1 != id2) :
                        message_id_set.add(message_id)
        else :
            if (tag_id_set):
                while (id1 not in person_tag_set):
                    id1 = get_exist_id(person_id_set)
            if (prob < 0.4):
                id2 = get_unexist_id(tag_id_set)
            elif (prob < 0.6):
                if (tag_id_set):
                    id2 = get_exist_id(tag_id_set)
                    while (id2 in person_tag_set[id1] and len(tag_id_set) > len(person_id_set[id1])):
                        id2 = get_exist_id(tag_id_set)
            else:
                if (id1 in person_tag_set.keys() and person_tag_set[id1]):
                    id2 = get_exist_id(person_tag_set[id1])
                    message_id_set.add(message_id)
    return instr + " " + message_id + " " + str(socialValue) + " " + str(type) + " " + id1 + " " + id2

def add_red_envelope_message(instr):
    prob = random.uniform(0, 1)
    type = random.choice((0, 1))
    message_id = get_unexist_id(message_id_set)
    money = random.randint(0, 200)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    if (person_id_set):
        id1 = get_exist_id(person_id_set)
        id2 = get_exist_id(person_id_set)
    if (prob < 0.3):
        if (message_id_set):
            message_id = get_exist_id(message_id_set)
    else:
        if (type == 0):
            if (prob < 0.4):
                id2 = id1
            elif (prob < 0.6):
                while (id1 in link_map.keys() and id2 in link_map[id1] and len(person_id_set) > len(link_map[id1])):
                    id2 = get_exist_id(person_id_set)
            else:
                if (id1 in link_map.keys() and link_map[id1]):
                    id2 = get_exist_id(link_map[id1])
                    message_id_set.add(message_id)
        else:
            if (tag_id_set):
                while (id1 not in person_tag_set.keys()):
                    id1 = get_exist_id(person_id_set)
            if (prob < 0.4):
                id2 = get_unexist_id(tag_id_set)
            elif (prob < 0.6):
                if (tag_id_set):
                    id2 = get_exist_id(tag_id_set)
                    while (id2 in person_tag_set[id1] and len(tag_id_set) > len(person_id_set[id1])):
                        id2 = get_exist_id(tag_id_set)
            else:
                if (id1 in person_tag_set.keys() and person_tag_set[id1]):
                    id2 = get_exist_id(person_tag_set[id1])
                    message_id_set.add(message_id)
    return instr + " " + message_id + " " + str(money) + " " + str(type) + " " + id1 + " " + id2

def add_forward_message(instr):
    prob = random.uniform(0, 1)
    type = random.choice((0, 1))
    message_id = get_unexist_id(message_id_set)
    article_id = get_unexist_id(article_id_set)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    if (person_id_set):
        id1 = get_exist_id(person_id_set)
        id2 = get_exist_id(person_id_set)
    if (prob < 0.3):
        if (message_id_set):
            message_id = get_exist_id(message_id_set)
    elif (prob < 0.5) :
        article_id = get_unexist_id(article_id_set)
    else :
        if (article_id_set) :
            article_id = get_exist_id(article_id_set)
        if (type == 0):
            if (prob < 0.6):
                id2 = id1
            elif (prob < 0.8):
                while (id1 in link_map.keys() and id2 in link_map[id1] and len(person_id_set) > len(link_map[id1])):
                    id2 = get_exist_id(person_id_set)
            else:
                if (id1 in link_map.keys() and link_map[id1]):
                    id2 = get_exist_id(link_map[id1])
                    message_id_set.add(message_id)
        else:
            if (tag_id_set):
                while (id1 not in person_tag_set.keys()):
                    id1 = get_exist_id(person_id_set)
            if (prob < 0.6):
                id2 = get_unexist_id(tag_id_set)
            elif (prob < 0.8):
                if (tag_id_set):
                    id2 = get_exist_id(tag_id_set)
                    while (id2 in person_tag_set[id1] and len(tag_id_set) > len(person_id_set[id1])):
                        id2 = get_exist_id(tag_id_set)
            else:
                if (id1 in person_tag_set.keys() and person_tag_set[id1]):
                    id2 = get_exist_id(person_tag_set[id1])
                    message_id_set.add(message_id)
    return instr + " " + message_id + " " + str(article_id) + " " + str(type) + " " + id1 + " " + id2

def add_emoji_message(instr):
    prob = random.uniform(0, 1)
    type = random.choice((0, 1))
    message_id = get_unexist_id(message_id_set)
    emoji_id = get_unexist_id(emoji_id_set)
    id1 = get_unexist_id(person_id_set)
    id2 = get_unexist_id(person_id_set)
    if (person_id_set):
        id1 = get_exist_id(person_id_set)
        id2 = get_exist_id(person_id_set)
    if (prob < 0.3):
        if (message_id_set):
            message_id = get_exist_id(message_id_set)
    elif (prob < 0.5):
        emoji_id = get_unexist_id(emoji_id_set)
    else:
        if (emoji_id_set):
            emoji_id = get_exist_id(emoji_id_set)
        if (type == 0):
            if (prob < 0.6):
                id2 = id1
            elif (prob < 0.8):
                while (id1 in link_map.keys() and id2 in link_map[id1] and len(person_id_set) > len(link_map[id1])):
                    id2 = get_exist_id(person_id_set)
            else:
                if (id1 in link_map.keys() and link_map[id1]):
                    id2 = get_exist_id(link_map[id1])
                    message_id_set.add(message_id)
        else:
            if (tag_id_set):
                while (id1 not in person_tag_set.keys()):
                    id1 = get_exist_id(person_id_set)
            if (prob < 0.6):
                id2 = get_unexist_id(tag_id_set)
            elif (prob < 0.8):
                if (tag_id_set):
                    id2 = get_exist_id(tag_id_set)
                    while (id2 in person_tag_set[id1] and len(tag_id_set) > len(person_id_set[id1])):
                        id2 = get_exist_id(tag_id_set)
            else:
                if (id1 in person_tag_set.keys() and person_tag_set[id1]):
                    id2 = get_exist_id(person_tag_set[id1])
                    message_id_set.add(message_id)
    return instr + " " + message_id + " " + str(emoji_id) + " " + str(type) + " " + id1 + " " + id2

def send_message(instr):
    message_id = get_unexist_id(message_id_set)
    if (message_id_set):
        message_id = get_exist_id(message_id_set)
    return instr + " " + message_id

def store_emoji_id(instr):
    prob = random.uniform(0, 1)
    emoji_id = get_unexist_id(emoji_id_set)
    if (prob > 0.3):
        if (emoji_id_set):
            emoji_id = get_exist_id(emoji_id_set)
    return instr + " " + emoji_id

def delete_cold_emoji(instr):
    limit = random.randint(0, 10)
    return instr + " " + str(limit)

def query_social_value(instr):
    prob = random.uniform(0, 1)
    id = get_unexist_id(person_id_set)
    if (prob > 0.5 and person_id_set):
        id = get_exist_id(person_id_set)
    return instr + " " + id

def query_received_messages(instr):
    prob = random.uniform(0, 1)
    id = get_unexist_id(person_id_set)
    if (prob > 0.5 and person_id_set):
        id = get_exist_id(person_id_set)
    return instr + " " + id

def query_popularity(instr):
    prob = random.uniform(0, 1)
    id = get_unexist_id(emoji_id_set)
    if (prob > 0.5 and emoji_id_set):
        id = get_exist_id(emoji_id_set)
    return instr + " " + id

def query_money(instr):
    prob = random.uniform(0, 1)
    id = get_unexist_id(person_id_set)
    if (prob > 0.5 and person_id_set):
        id = get_exist_id(person_id_set)
    return instr + " " + id

if __name__ == '__main__':
    # f = open("data.txt", "w")
    # sys.stdout = f
    n = 200
    for i in range(1) :
        prob = random.randint(0, 1)
        if prob == 2 :
            instr = load_network("ln")
            print(instr)
        for i in range(n) :
            instr = get_instr()
            while instr is None:
                instr = get_instr()
            print(instr)
            # print(person_id_set)
            # print(link_map)
            # print(tag_id_set)
            # print(tag_map)
