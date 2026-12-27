-- Original short learning stories written for this project. No third-party book, film or TV text is included.
-- Engagement counters deliberately start at zero and must only grow from real user activity.
-- Older project schemas created some interaction fields without database defaults.
-- Keep this migration compatible and ensure these counters are always genuine zeroes at creation.
ALTER TABLE stories
    MODIFY COLUMN view_count INT NOT NULL DEFAULT 0,
    MODIFY COLUMN like_count INT NOT NULL DEFAULT 0,
    MODIFY COLUMN students_count INT NOT NULL DEFAULT 0,
    MODIFY COLUMN rating DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    MODIFY COLUMN review_count INT NOT NULL DEFAULT 0;

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'The Lost Metro Card', '遗失的地铁卡', 'An A1 city-life story about asking for help after losing a metro card.', 'A1', 'travel', 1, 6, 1, 2, NOW(), JSON_ARRAY('daily life','transport'), JSON_ARRAY('ask for help','buy a ticket'), JSON_ARRAY('beginner'), 'green'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'The Lost Metro Card');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'A Small Problem', '一个小麻烦', 1,
'Mia gets off the train and looks in her bag. Her metro card is not there. She checks her coat and her pockets, but she cannot find it. At the station desk, she says, "Hello. I lost my card." The worker smiles and asks for her name. Mia shows her student card. The worker gives her a paper ticket for today. Mia says thank you. On the way home, she finds the metro card inside a book in her bag. She laughs at her small problem.',
'Mia 下火车后查看包里，发现地铁卡不见了。她检查外套和口袋，仍没找到。在服务台，她说自己弄丢了卡。工作人员询问姓名，Mia 出示学生证后拿到一张当天可用的纸质车票。回家路上，她在包里的一本书中找到了地铁卡，并为这个小麻烦笑了起来。',
'Practice polite help-seeking: "I lost…", "Can you help me?" and "Thank you."', 'Many stations have an information desk; a temporary ticket may depend on local policy.', 6, 2
FROM stories WHERE title = 'The Lost Metro Card' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'The Library Window', '图书馆的窗边', 'An A1 campus story about finding a quiet place to study.', 'A1', 'campus', 1, 6, 1, 2, NOW(), JSON_ARRAY('campus','study'), JSON_ARRAY('describe a place','daily routine'), JSON_ARRAY('beginner'), 'green'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'The Library Window');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'The Quiet Seat', '安静的座位', 1,
'Leo wants to study after class. The library is busy, and every table is full. He walks upstairs and sees one empty seat by a large window. Outside, rain falls softly on the trees. Leo opens his notebook and writes a short plan: read ten pages, learn five words, and send one email. A girl at the next table whispers, "Is this seat free?" Leo points to the chair beside him. "Yes, it is." Soon they are both studying quietly.',
'Leo 下课后想学习，但图书馆很忙，每张桌子都坐满了。他上楼，在一扇大窗旁找到一个空位。窗外细雨落在树上。他列下计划：读十页、学五个单词、发一封邮件。隔壁一位女生小声问座位是否空着，Leo 请她坐下。两人安静地学习起来。',
'Notice simple location phrases: "by the window", "upstairs", and "next to".', 'Libraries often use quiet floors or zones, so check signs before talking.', 6, 2
FROM stories WHERE title = 'The Library Window' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'A Recipe for Sunday', '星期天的食谱', 'An A2 food story about cooking a family recipe together.', 'A2', 'dining', 2, 7, 1, 2, NOW(), JSON_ARRAY('food','family'), JSON_ARRAY('follow instructions','quantity words'), JSON_ARRAY('elementary'), 'green'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'A Recipe for Sunday');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'The Missing Lemon', '少了一颗柠檬', 1,
'On Sunday morning, Nora decides to cook her grandmother''s soup. The recipe needs carrots, beans, rice, and one lemon. Her brother Ben cuts the vegetables while Nora looks for the lemon. There is only an orange in the kitchen. "Can we use this?" Ben asks. Nora reads the recipe again. It says the lemon makes the soup fresh, but it is not the main ingredient. They add a little orange juice instead. At lunch, their grandmother tastes the soup and smiles. "It is different," she says, "but it is good."',
'周日早上，Nora 决定做祖母的汤。食谱需要胡萝卜、豆子、米和一颗柠檬。弟弟 Ben 切菜时，Nora 发现厨房里只有橙子。她重新阅读食谱，决定用一点橙汁代替。午餐时，祖母尝了尝，说味道不同，但很好吃。',
'Practice recipe language: need, add, cut, taste, and a little.', 'Home recipes are often adapted when ingredients are unavailable; this is normal in everyday cooking.', 7, 2
FROM stories WHERE title = 'A Recipe for Sunday' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'The Green Bicycle', '绿色自行车', 'An A2 neighborhood story about returning something that was lost.', 'A2', 'daily', 2, 7, 1, 2, NOW(), JSON_ARRAY('neighborhood','kindness'), JSON_ARRAY('past events','describe objects'), JSON_ARRAY('elementary'), 'green'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'The Green Bicycle');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'A Note on the Basket', '车篮里的纸条', 1,
'After work, Sam sees a green bicycle near the park gate. It has no lock, but there is a small note in the basket: "Please call Anna if you find this bike." Sam calls the number. Anna answers quickly. She says her little sister left the bicycle near the playground and cannot remember where. Sam waits by the gate until Anna arrives. The sister runs to the bicycle and hugs it. Anna offers Sam some money, but he says no. "A thank-you is enough," he says.',
'下班后，Sam 在公园门口看见一辆绿色自行车，没有上锁，车篮里有一张纸条，写着失主 Anna 的电话。他打电话联系 Anna，得知她的妹妹把车停在游乐场附近后忘了位置。Sam 在门口等她们到来。妹妹抱住自行车，Anna 想给 Sam 钱，他婉拒了，说一句谢谢就足够。',
'Review past tense verbs: saw, called, left, arrived, and offered.', 'Returning lost property through a direct contact can be helpful, but use a public place for safety.', 7, 2
FROM stories WHERE title = 'The Green Bicycle' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'The Last Seat on Train Eight', '八号列车的最后一个座位', 'An A2 travel story about a small act of consideration on a crowded train.', 'A2', 'travel', 2, 7, 1, 2, NOW(), JSON_ARRAY('travel','kindness'), JSON_ARRAY('make suggestions','travel vocabulary'), JSON_ARRAY('elementary'), 'green'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'The Last Seat on Train Eight');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'Room for One More', '再腾一个座位', 1,
'Train Eight is full after the football match. Priya finds the last empty seat and puts her bag on her knees. At the next stop, an older man enters with a walking stick. Priya stands up at once. "Would you like to sit here?" she asks. The man thanks her, but a teenager nearby moves his backpack and makes room for Priya beside him. During the ride, the three passengers talk about the match. When Priya gets off, she realizes that a crowded train can still feel friendly.',
'足球赛后，八号列车很拥挤。Priya 找到最后一个空座位，把包放在膝盖上。下一站一位拄拐杖的老人上车，她立即起身让座。附近的一名少年挪开背包，给 Priya 腾出位置。路上三人聊起比赛，Priya 下车时觉得拥挤的列车也可以很友好。',
'Use polite offers: "Would you like to…?" and "Please, take my seat."', 'Giving up a seat to someone who needs it is a common courtesy on public transport.', 7, 2
FROM stories WHERE title = 'The Last Seat on Train Eight' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'Night Shift at Harbor Cafe', '港湾咖啡馆的夜班', 'A B1 workplace story about solving a customer-service problem calmly.', 'B1', 'business', 3, 8, 1, 2, NOW(), JSON_ARRAY('workplace','service'), JSON_ARRAY('handle a complaint','professional tone'), JSON_ARRAY('intermediate'), 'purple'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'Night Shift at Harbor Cafe');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'The Wrong Order', '送错的订单', 1,
'During a busy Friday night, Elena is the only server at Harbor Cafe. A customer says his meal is not what he ordered. Elena checks the receipt and sees that the kitchen made a mistake. Instead of arguing, she apologizes, offers a replacement, and tells him exactly how long it will take. While he waits, she brings water and updates him twice. The new meal arrives ten minutes later. Before leaving, the customer says, "You handled that well." Elena writes down what happened for the morning manager, so the team can avoid the same mistake tomorrow.',
'一个繁忙的周五晚上，Elena 是港湾咖啡馆唯一的服务员。一位顾客说拿到的餐点不是自己点的。Elena 查看小票，确认厨房出错。她没有争辩，而是道歉、提供重做，并说明需要多久。等待期间，她送来水并两次告知进度。顾客离开前称赞她处理得好。Elena 记录了事件，方便早班经理帮助团队避免同样的问题。',
'Study service recovery phrases: apologize, offer a replacement, keep someone updated, and avoid a mistake.', 'Clear updates often matter as much as the final solution in customer service.', 8, 2
FROM stories WHERE title = 'Night Shift at Harbor Cafe' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'The Map in the Rain', '雨中的地图', 'A B1 travel story about changing a plan when the weather changes.', 'B1', 'travel', 3, 8, 1, 2, NOW(), JSON_ARRAY('travel','problem solving'), JSON_ARRAY('give directions','adapt plans'), JSON_ARRAY('intermediate'), 'purple'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'The Map in the Rain');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'A Different Route', '另一条路线', 1,
'Marta and Owen planned to walk to the old lighthouse, but heavy rain begins just after breakfast. Their paper map becomes wet and the ink starts to run. At a small bakery, the owner notices their problem and suggests taking a local bus to the hill instead. She draws a simple new route on a dry receipt and marks a stop near a museum. The pair follow her advice. They do not reach the lighthouse, but they discover a quiet exhibition about the town''s fishermen. Later, the rain stops, and they decide that a changed plan can still be a good plan.',
'Marta 和 Owen 原计划步行去老灯塔，但早餐后下起大雨。纸质地图被淋湿，墨迹开始晕开。在一家小面包店里，店主建议他们坐本地公交去山上，并在干燥的小票上画出新路线。两人没有到达灯塔，却发现了一场关于小镇渔民的安静展览。雨停后，他们认为改变计划也可以带来好体验。',
'Practice alternatives and suggestions: instead, suggest, follow advice, and decide to.', 'Local advice can lead to less crowded places, but always confirm transport schedules yourself.', 8, 2
FROM stories WHERE title = 'The Map in the Rain' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'The Quiet Repair Shop', '安静的修理店', 'A B1 community story about repairing an object instead of replacing it.', 'B1', 'daily', 3, 8, 1, 2, NOW(), JSON_ARRAY('community','sustainability'), JSON_ARRAY('explain a problem','make a decision'), JSON_ARRAY('intermediate'), 'purple'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'The Quiet Repair Shop');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'More Than a Lamp', '不只是一盏灯', 1,
'Jin brings an old desk lamp to a repair shop on a narrow street. The lamp belonged to his father, but it has not worked for months. The repairer examines the cable and explains that one small part is broken. A new lamp would be cheaper, she admits, yet she can repair this one by tomorrow. Jin chooses the repair. When he returns, the lamp gives a warm light again. He notices a label on the counter: "Repair what still matters." At home, the lamp does not just light his desk; it reminds him to care for useful things.',
'Jin 把一盏旧台灯带到狭窄街道上的修理店。这盏灯属于父亲，但已经坏了数月。修理师检查电线后说明只坏了一个小零件。她承认买新灯会更便宜，但可以在第二天修好。Jin 选择维修。取回时，台灯再次发出温暖的光。他看到柜台标签写着“修好仍然重要的东西”。回家后，这盏灯不仅照亮书桌，也提醒他珍惜有用之物。',
'Focus on contrast: cheaper, yet, choose, and not just… but…', 'Repair services can reduce waste, especially for objects with personal value.', 8, 2
FROM stories WHERE title = 'The Quiet Repair Shop' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'Signals from the Hill', '山丘上的信号', 'A B2 speculative story about collaboration during an unexpected blackout.', 'B2', 'sci-fi', 4, 9, 1, 2, NOW(), JSON_ARRAY('science fiction','community'), JSON_ARRAY('infer meaning','discuss uncertainty'), JSON_ARRAY('upper intermediate'), 'rose'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'Signals from the Hill');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'The Light That Answered', '回应的灯光', 1,
'When the town loses power, most people assume that a storm has damaged the main line. But Nadiya, who volunteers at the weather station, notices a sequence of lights on the hill: three short flashes, then one long flash. She records the pattern and shares it with a group of neighbors. Rather than calling it a mystery, they compare it with emergency signals listed in an old handbook. The pattern is not a warning from space; it is a broken relay station asking for a manual reset. By morning, a technician restores the connection. Nadiya keeps the recording, not because it was strange, but because careful observation turned confusion into a solution.',
'小镇停电后，大多数人以为是暴风雨损坏了主线路。但在气象站做志愿者的 Nadiya 注意到山丘上的灯光有规律：三短一长。她记录下来并与邻居分享。大家没有把它叫作神秘现象，而是与旧手册中的紧急信号对照。原来是故障中继站请求手动重置。第二天早晨，技术人员恢复了连接。Nadiya 保留录音，因为细心观察把困惑变成了解决方案。',
'Notice inference language: assume, rather than, compare, and turn A into B.', 'Scientific thinking often begins with recording a pattern before making a claim.', 9, 2
FROM stories WHERE title = 'Signals from the Hill' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);

INSERT INTO stories (title, title_cn, description, cefr_level, category, difficulty, estimated_minutes, total_chapters, status, published_at, tags, objectives, audience, level_color)
SELECT 'The Small Museum of Tomorrow', '明日小博物馆', 'A B2 culture story about a museum that collects ordinary objects and future memories.', 'B2', 'culture', 4, 9, 1, 2, NOW(), JSON_ARRAY('culture','future'), JSON_ARRAY('express opinion','abstract nouns'), JSON_ARRAY('upper intermediate'), 'rose'
WHERE NOT EXISTS (SELECT 1 FROM stories WHERE title = 'The Small Museum of Tomorrow');
INSERT INTO chapters (story_id, chapter_number, title, title_cn, order_index, reading_content_en, reading_content_cn, ai_context_insight, cultural_tips, estimated_minutes, status)
SELECT id, 1, 'An Object With a Story', '带着故事的物件', 1,
'At the Small Museum of Tomorrow, visitors are invited to donate an ordinary object and a note about why it matters. A retired nurse leaves a key from a hospital locker. A child contributes a cracked phone case that once belonged to her grandmother. Curator Imani explains that the museum is not trying to predict the future. Instead, it asks what people will want to remember about everyday life. Some visitors find the displays too simple; others stay for hours, reading the notes. Before leaving, Imani writes her own label for an empty shelf: "Reserved for the thing we almost forgot mattered."',
'在“明日小博物馆”，参观者可以捐赠一件普通物品，并写下它为何重要。一位退休护士留下医院储物柜的钥匙；一名儿童捐出祖母曾使用的裂纹手机壳。馆长 Imani 说博物馆并非预测未来，而是思考人们想记住怎样的日常生活。有些人觉得展品过于简单，另一些人却停留数小时阅读说明。离开前，Imani 为一排空架写下标签：“留给我们几乎忘记重要的东西。”',
'Explore abstract ideas: memory, value, contribute, preserve, and ordinary.', 'Museums can collect social history through everyday objects, not only rare artworks.', 9, 2
FROM stories WHERE title = 'The Small Museum of Tomorrow' AND NOT EXISTS (SELECT 1 FROM chapters c WHERE c.story_id = stories.id AND c.chapter_number = 1);
