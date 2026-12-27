/**
 * 本地种子数据 - 后端无响应时使用, 保证 UI 永远有内容展示
 * 不同故事的内容完全不一样, 真正的"动态内容"
 */

export const stories = [
  {
    id: 1,
    title: 'The Business Interview',
    titleCn: '商务面试',
    description: '在高风险的硅谷场景中, 驾驭复杂的企业术语并掌握谈判的艺术。',
    category: 'business',
    cefrLevel: 'B2',
    estimatedMinutes: 45,
    totalChapters: 5,
    coverImageUrl: 'https://images.unsplash.com/photo-1521737604893-d14cc237f11d?w=600&q=80',
  },
  {
    id: 2,
    title: 'Campus Life',
    titleCn: '校园生活',
    description: '从交作业到社团招新, 体验真实北美大学校园英语。',
    category: 'campus',
    cefrLevel: 'B1',
    estimatedMinutes: 30,
    totalChapters: 3,
    coverImageUrl: 'https://images.unsplash.com/photo-1523050854058-8df90110c9f1?w=600&q=80',
  },
  {
    id: 3,
    title: 'Coffee Shop Conversations',
    titleCn: '咖啡馆对话',
    description: '在日常咖啡馆场景里打磨下单、退换与闲聊的英语。',
    category: 'dining',
    cefrLevel: 'A2',
    estimatedMinutes: 20,
    totalChapters: 3,
    coverImageUrl: 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=600&q=80',
  },
  {
    id: 4,
    title: 'Crisis in the Boardroom',
    titleCn: '会议室危机',
    description: '在高压的跨国并购案中, 新晋经理需要用英语化解会议室里的文化冲突与意见分歧。',
    category: 'business',
    cefrLevel: 'B2',
    estimatedMinutes: 45,
    totalChapters: 3,
    coverImageUrl: 'https://images.unsplash.com/photo-1497366216548-37526070297c?w=600&q=80',
  },
  {
    id: 5,
    title: 'Luxury Hotel Etiquette',
    titleCn: '豪华酒店礼仪',
    description: '前台、礼宾、客房服务的实战对话, 掌握酒店行业专业用语与服务流程。',
    category: 'hotel',
    cefrLevel: 'B1',
    estimatedMinutes: 40,
    totalChapters: 3,
    coverImageUrl: 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=600&q=80',
  },
  {
    id: 6,
    title: 'Echoes in the Valley',
    titleCn: '山谷回声',
    description: '跟随一位背包客的脚步, 在文艺复兴之城迷路、问路、入乡随俗。',
    category: 'travel',
    cefrLevel: 'A2',
    estimatedMinutes: 30,
    totalChapters: 3,
    coverImageUrl: 'https://images.unsplash.com/photo-1502602898657-3e91760cbb34?w=600&q=80',
  },
]

// 不同故事的章节内容 - 每本故事都是独特的内容
export const chapters = {
  // === Business Interview (B2 商务面试) ===
  1: {
    1: {
      id: 1, storyId: 1, chapterNumber: 1,
      title: 'The First Round', titleCn: '第一轮面试',
      readingContentEn: `Emily took a deep breath before stepping into the glass-walled conference room. Three pairs of eyes turned toward her as the door closed with a soft click. The man in the center extended his hand.

"Good morning, Emily. I'm David Chen, the head of product. Thank you for making the time."

Emily smiled, firm and professional. "Good morning, Mr. Chen. It's a pleasure to meet you in person."

David gestured toward the chair. "Please, have a seat. Can I offer you some water or coffee before we begin?"

"No, thank you. I'm perfectly fine."

"Excellent. Let's start with a quick overview of your background. Walk us through your journey from your first role to where you are today."`,
      readingContentCn: 'Emily 深吸一口气, 走进玻璃墙会议室。三双眼睛在她关上门时转向她。中间的男人伸出手。\n\n"早上好, Emily。我是 David Chen, 产品负责人。感谢你抽出时间。"\n\nEmily 笑着, 坚定而专业: "早上好, Chen 先生。很高兴与您当面交流。"\n\nDavid 示意椅子: "请坐。我们开始前, 需要点水或咖啡吗?"\n\n"不用了, 谢谢。我很好。"\n\n"好的。让我们先快速了解一下你的背景。从你的第一份工作走到今天, 给我们介绍一下。"',
      aiContextInsight: '本段展示了西方商务面试中专业的开场白表达方式。',
      culturalTips: '在西方企业面试中, 保持眼神交流和自信的姿势与口头回答一样重要。',
      estimatedMinutes: 15,
    },
    2: {
      id: 2, storyId: 1, chapterNumber: 2,
      title: 'The Technical Questions', titleCn: '技术问题',
      readingContentEn: `The panel shifted their attention to the technical aspect of the role. Sarah, the engineering manager, leaned forward.

"Emily, I noticed on your resume that you led the migration of the analytics platform. Can you tell us about a specific technical challenge you faced during that project?"

Emily nodded. "Of course. The biggest hurdle was migrating from a monolithic architecture to microservices without disrupting the live data pipeline. We had to maintain zero downtime while refactoring the entire backend."

Sarah raised an eyebrow. "That's ambitious. How did you approach it?"

"We used the strangler fig pattern—gradually replacing legacy modules while keeping the system functional. I designed the migration in four phases, each with clear rollback procedures."`,
      readingContentCn: '评审团将注意力转向该角色的技术层面。工程经理 Sarah 倾身向前。\n\n"Emily, 我在你的简历上注意到你领导了分析平台的迁移。能告诉我们那个项目中你遇到的一个具体技术挑战吗?"\n\nEmily 点头: "当然。最大的障碍是将单体架构迁移到微服务, 同时不中断实时数据管道。我们必须在重构整个后端的同时保持零停机时间。"\n\nSarah 挑眉: "这很有野心。你是如何处理的?"\n\n"我们使用了 strangler fig 模式——在保持系统运行的同时逐步替换遗留模块。我将迁移设计为四个阶段, 每个阶段都有清晰的回滚流程。"',
      aiContextInsight: '专业术语展示了候选人的行业知识深度。',
      culturalTips: '技术问题需要具体实例支撑, 避免泛泛而谈。',
      estimatedMinutes: 15,
    },
    3: {
      id: 3, storyId: 1, chapterNumber: 3,
      title: 'The Scenario Challenge', titleCn: '情景挑战',
      readingContentEn: `David folded his hands on the table. "Now, here's a scenario. If we hand you the reins to our Q3 launch, what is your immediate plan to mitigate the supply chain bottlenecks we have been experiencing?"

Emily paused briefly, organizing her thoughts.

"First, I would establish a war room with daily stand-ups. Second, I would map the bottlenecks by their root cause—supplier, logistics, or inventory. Third, for each critical bottleneck, I would identify at least two alternative suppliers or routes to de-risk the pipeline."

David exchanged a glance with the panel. "How would you measure success?"

"Time-to-recover, supplier fill rate, and inventory turnover. I'd set targets for each within the first week and review weekly."`,
      readingContentCn: 'David 把双手放在桌上: "现在, 假设一个情景。如果把 Q3 发布的控制权交给你, 减轻我们一直面临的供应链瓶颈, 你最初的计划是什么?"\n\nEmily 短暂停顿, 整理思路。\n\n"首先, 我会建立一个作战室, 每日站会。其次, 我会按根本原因对瓶颈分类——供应商、物流或库存。第三, 对每个关键瓶颈, 我会识别至少两个备用供应商或路线, 以降低管道风险。"\n\nDavid 与评审团交换眼神: "你如何衡量成功?"\n\n"恢复时间、供应商填充率和库存周转率。我会在第一周内为每个设定目标, 并每周复盘。"',
      aiContextInsight: '压力面试问题考验候选人的应变能力和战略思维。',
      culturalTips: '回答情景问题时, 采用 STAR 法则 (情境、任务、行动、结果) 会让你的回答更有条理。',
      estimatedMinutes: 20,
    },
    4: {
      id: 4, storyId: 1, chapterNumber: 4,
      title: 'The Cultural Fit', titleCn: '文化契合',
      readingContentEn: `The woman in the center, whom Emily recognized as the Chief People Officer, leaned forward with a warm smile.

"Emily, we foster a culture of radical candor here. Dissent is welcomed but must be grounded in data. Can you share an example where you disagreed with your manager and how you handled it?"

Emily nodded slowly. "At my previous company, my manager wanted to deprecate a feature I had built. I believed it still served a niche but loyal user base. Instead of pushing back in a meeting, I prepared a data brief showing usage patterns, NPS scores, and revenue impact."

"And?"

"I presented the brief one-on-one. He reviewed it, and we agreed to keep the feature for one more quarter while we built an alternative. Six months later, the feature became the foundation for a new product line."`,
      readingContentCn: 'Emily 认出中间的女人是首席人事官, 她带着温暖的笑容倾身向前。\n\n"Emily, 我们推崇「极致坦诚」的文化。欢迎不同意见, 但必须以数据为依据。你能分享一个你与经理意见不合的例子, 以及你是如何处理的吗?"\n\nEmily 缓缓点头: "在上一家公司, 我的经理想要下线我构建的一个功能。我相信它仍服务于一个虽小但忠诚的用户群。我没有在会议上直接反对, 而是准备了一份数据简报, 展示使用模式、NPS 评分和收入影响。"\n\n"然后呢?"\n\n"我一对一地呈现了简报。他审阅后, 我们同意保留该功能一个季度, 同时我们构建替代方案。六个月后, 这个功能成为新产品线的基石。"',
      aiContextInsight: '文化契合度是现代招聘的重要考量因素。',
      culturalTips: '在谈论团队合作时, 强调倾听和尊重不同意见的重要性。',
      estimatedMinutes: 15,
    },
    5: {
      id: 5, storyId: 1, chapterNumber: 5,
      title: 'The Final Round', titleCn: '最终轮',
      readingContentEn: `Emily opened her portfolio with deliberate, measured pace, deliberately choosing not to apologize for the silent pause that filled the room.

"Here's the work I'm most proud of," she began, flipping to the first slide. "When I joined Acme Corp, churn was at 18%. Through systematic user research, we identified the top three pain points and rebuilt the onboarding flow. Within six months, churn dropped to 11%."

Sarah leaned in. "That's significant. What was the most counterintuitive insight?"

"That users didn't want more features—they wanted fewer, better ones. We cut 14 features and rebuilt the core experience around three."

David stood and extended his hand. "Thank you, Emily. We will be in touch within the week."`,
      readingContentCn: 'Emily 从容不迫地打开她的作品集, 有意不为自己制造的停顿道歉。\n\n"这是我最自豪的工作," 她翻到第一页开始。"当我加入 Acme Corp 时, 流失率是 18%。通过系统的用户研究, 我们识别了前三大痛点, 并重建了入门流程。六个月内, 流失率降至 11%。"\n\nSarah 倾身: "这很显著。最反直觉的洞察是什么?"\n\n"用户不想要更多功能——他们想要更少但更好的功能。我们砍掉了 14 个功能, 围绕三个核心重建体验。"\n\nDavid 站起来伸出手: "谢谢你, Emily。我们将在这一周内联系你。"',
      aiContextInsight: '"Skip the pleasantries" 表明沟通方式转向高压、直接的风格。',
      culturalTips: '在最后的陈述中, 用具体成就量化你的贡献更有说服力。',
      estimatedMinutes: 20,
    },
  },
  // === Campus Life (B1 校园生活) ===
  2: {
    1: {
      id: 6, storyId: 2, chapterNumber: 1,
      title: 'Orientation Day', titleCn: '迎新日',
      readingContentEn: `The campus was buzzing with excitement as new students gathered in the quad. Yuxin clutched her campus map, slightly overwhelmed by the sheer size of the university.

"Excuse me," she said, tapping the shoulder of a friendly-looking student in a bright yellow hoodie. "Could you point me to the welcome tent?"

The student smiled. "Of course! It's right behind that big oak tree. Are you a freshman?"

"Yes, I just flew in from Shanghai yesterday. Everything still feels so new."

"I totally get it. I'm Marcus, by the way. I was a freshman last year. Want me to walk you over?"

Yuxin's face lit up. "Really? That would be amazing. Thank you so much!"`,
      readingContentCn: '校园里充满了兴奋的气息, 新生在广场聚集。Yuxin 紧紧攥着校园地图, 对大学的庞大规模感到些许不知所措。\n\n"打扰一下," 她轻轻拍了拍一个穿亮黄色连帽衫、看起来友好的学生。"能告诉我迎新帐篷在哪里吗?"\n\n学生微笑: "当然!就在那棵大橡树后面。你是大一新生吗?"\n\n"是的, 我昨天刚从上海飞过来。一切都还是很新鲜。"\n\n"我完全理解。我是 Marcus, 顺便说一下。我去年是大一新生。让我带你过去好吗?"\n\nYuxin 的脸亮了起来: "真的吗?那太棒了。非常感谢!"',
      aiContextInsight: '校园场景展示了北美大学特有的迎新文化。',
      culturalTips: '北美大学非常重视课外活动和社团参与, 这在入学第一周就开始了。',
      estimatedMinutes: 15,
    },
    2: {
      id: 7, storyId: 2, chapterNumber: 2,
      title: 'The First Lecture', titleCn: '第一堂课',
      readingContentEn: `Professor Thompson walked into the lecture hall with a stack of papers, his gray beard neatly trimmed. The room quieted immediately.

"Good morning, everyone. Welcome to Introduction to Cognitive Science. Before we begin, let me set one ground rule: there are no stupid questions in this room."

A few students exchanged glances. The professor continued.

"This semester, we will explore how the mind works—from perception to memory to language. But here's the thing: I don't just want you to memorize facts. I want you to challenge assumptions."

He looked directly at Yuxin, who was furiously taking notes.

"Yes, you in the second row. What's your name?"

"Y-Yuxin," she stammered.

"What brings you to cognitive science, Yuxin?"`,
      readingContentCn: 'Thompson 教授拿着一叠纸走进阶梯教室, 灰色胡须修剪整齐。教室立刻安静下来。\n\n"早上好, 各位。欢迎来到认知科学导论。在我们开始之前, 我先立一条规矩: 这个教室里没有愚蠢的问题。"\n\n几个学生交换眼神。教授继续。\n\n"这学期, 我们将探讨心智如何运作——从感知到记忆到语言。但关键点是: 我不只想让你们死记硬背。我想让你们挑战假设。"\n\n他直接看向 Yuxin, 她正在疯狂地做笔记。\n\n"是的, 第二排的这位。你叫什么名字?"\n\n"Y-Yuxin," 她结巴地说。\n\n"是什么吸引你来到认知科学, Yuxin?"',
      aiContextInsight: '学术场景中常见的课堂用语和教授风格。',
      culturalTips: '在北美大学, 主动提问和参与讨论是被强烈鼓励的。',
      estimatedMinutes: 15,
    },
    3: {
      id: 8, storyId: 2, chapterNumber: 3,
      title: 'The Group Project', titleCn: '小组项目',
      readingContentEn: `The professor announced the group project assignment with enthusiasm. "You will work in teams of four to design and execute an original experiment. Topics are open, but the methodology must be rigorous."

Yuxin looked around nervously. She didn't know anyone in class. Marcus, who had become a friend over the past weeks, noticed her hesitation.

"Hey, want to join my group? We're still one person short."

"Really? That would be perfect. What's your topic?"

"We were thinking about how social media affects attention span. But we need someone who's good at data analysis."

"I can do that," Yuxin said, smiling. "I'm actually a stats minor."

Marcus grinned. "Then we're set. Let me introduce you to the team."`,
      readingContentCn: '教授热情地宣布了小组项目任务。"你们将以四人为一组, 设计并执行一个原创实验。题目开放, 但方法必须严谨。"\n\nYuxin 紧张地环顾四周。她不认识班上的任何人。过去几周成为朋友的 Marcus 注意到她的犹豫。\n\n"嘿, 想加入我们组吗?我们还差一个人。"\n\n"真的吗?那太好了。你们的主题是什么?"\n\n"我们在考虑社交媒体如何影响注意力跨度。但我们需要一个擅长数据分析的人。"\n\n"我可以做," Yuxin 笑着说。"我实际上辅修统计。"\n\nMarcus 咧嘴笑: "那就这么定了。我介绍你认识团队。"',
      aiContextInsight: '小组项目是大学学习的重要组成部分, 也是文化适应的好机会。',
      culturalTips: '在多元文化团队中, 明确分工和定期沟通是成功的关键。',
      estimatedMinutes: 20,
    },
  },
  // === Coffee Shop (A2 咖啡馆) ===
  3: {
    1: {
      id: 9, storyId: 3, chapterNumber: 1,
      title: 'Ordering Coffee', titleCn: '点咖啡',
      readingContentEn: `Mia pushed open the door of Sunrise Cafe, the little bell above the entrance jingling cheerfully. The smell of freshly ground coffee beans wrapped around her like a warm blanket.

"Hi, welcome to Sunrise Cafe! What can I get for you today?" The barista, a young man with a bright smile, greeted her from behind the counter.

"Hi! Umm, can I get a..." Mia hesitated, scanning the menu on the chalkboard. "What's the difference between a latte and a cappuccino?"

"Great question! A latte has more steamed milk and a thin layer of foam. A cappuccino has equal parts espresso, steamed milk, and foam—so it's foamier."

"Oh, I see. Then I'll have a medium latte, please. With oat milk if you have it."

"Sure thing. Anything to eat?"

"Just the latte for now, thanks."`,
      readingContentCn: 'Mia 推开日出咖啡馆的门, 上方的小铃铛欢快地响起。新鲜研磨的咖啡豆香气像温暖的毯子一样包裹着她。\n\n"嗨, 欢迎来到日出咖啡馆!今天要点些什么?"咖啡师, 一个带着灿烂笑容的年轻人, 在柜台后面招呼她。\n\n"嗨!呃, 我能要一杯……" Mia 犹豫着, 扫视着黑板上的菜单。"拿铁和卡布奇诺有什么区别?"\n\n"好问题!拿铁有更多蒸奶和一层薄薄的奶泡。卡布奇诺有等量的浓缩咖啡、蒸奶和奶泡——所以更起泡。"\n\n"哦, 我懂了。那我要中杯拿铁, 谢谢。如果有燕麦奶的话请用燕麦奶。"\n\n"没问题。要点什么吃的吗?"\n\n"暂时只要拿铁, 谢谢。"',
      aiContextInsight: '日常服务场景中的礼貌用语和常用表达。',
      culturalTips: '在英语国家点咖啡时, 了解常见的咖啡种类和尺寸表达很重要。',
      estimatedMinutes: 12,
    },
    2: {
      id: 10, storyId: 3, chapterNumber: 2,
      title: 'Making Changes', titleCn: '修改订单',
      readingContentEn: `"Actually, can I change the size to large? And no ice please." Mia suddenly remembered she had a long walk ahead and was in no hurry for the ice to melt.

"Of course! Let me update that for you. Anything else?"

"Hmm, could you add an extra shot of espresso? I have a long day ahead."

"Sure, that will be an extra dollar. So one large iced—oops, sorry—hot latte with oat milk and an extra shot. Got it!"

"Thank you so much. I'm so sorry for the changes."

"Don't worry about it at all! We get it all the time. Your total is six fifty."`,
      readingContentCn: '"其实, 能帮我换成大杯吗?而且不要加冰。"Mia 突然想起她要走很长一段路, 不希望冰融化。\n\n"当然!我帮你更新一下。还有别的吗?"\n\n"嗯, 能多加一份浓缩吗?我今天有很长的一天。"\n\n"好的, 这要额外一美元。所以是一大杯冰——哎呀, 抱歉——热拿铁, 加燕麦奶, 多一份浓缩。记住了!"\n\n"非常感谢。非常抱歉要修改。"\n\n"完全不用担心!我们经常遇到。总共六块五。"',
      aiContextInsight: '修改订单的场景展示了在服务行业中如何得体地进行沟通。',
      culturalTips: '修改订单时使用 "Actually" 开头比直接说 "No" 更礼貌。',
      estimatedMinutes: 12,
    },
    3: {
      id: 11, storyId: 3, chapterNumber: 3,
      title: 'Complex Orders', titleCn: '复杂的订单',
      readingContentEn: `"I'd like a venti oat milk latte with an extra shot, no sugar, but add vanilla." A woman in a sharp blazer stepped up to the counter, her order rolling off her tongue without a pause.

"Got it. Hot or iced?"

"Hot, please. And could you make it with half-caf? I have an early morning meeting tomorrow."

"Half-caf venti oat milk latte, extra shot, no sugar, vanilla, hot. Anything else?"

"Actually, yes. Can I add a blueberry muffin? I'll take it warmed up if possible."

"Of course. Coming right up. Your total will be eight seventy-five."`,
      readingContentCn: '"我要一杯超大杯燕麦奶拿铁, 加一份浓缩, 不加糖, 但加香草。"一个穿着利落西装外套的女士走到柜台前, 她的订单一口气说出。\n\n"好的。热的还是冰的?"\n\n"热的, 谢谢。能不能做成低因的?我明天有早会。"\n\n"低因超大杯燕麦奶拿铁, 加一份浓缩, 不加糖, 香草, 热的。还有别的吗?"\n\n"其实, 是的。能加一个蓝莓松饼吗?如果可以的话请加热。"\n\n"当然。马上就好。总共八块七毛五。"',
      aiContextInsight: '复杂的订单展示了如何在服务业中进行精确沟通。',
      culturalTips: '在英语国家, 定制化订单非常普遍, 学会准确表达自己的需求是必备技能。',
      estimatedMinutes: 15,
    },
  },
  // === Crisis in the Boardroom ===
  4: {
    1: {
      id: 12, storyId: 4, chapterNumber: 1,
      title: 'The Merger Announcement', titleCn: '合并公告',
      readingContentEn: `The boardroom fell silent as Jonathan, the newly appointed VP of Operations, walked in. He had been with the company for barely six months, and now he was about to deliver the news that would change everything.

"Thank you all for coming on short notice. As you may have heard, the board has approved the merger with Apex Industries, effective next quarter."

Whispers spread across the room. Jonathan held up his hand.

"I understand the concern. Many of you are wondering what this means for your roles, your teams, and the culture you've helped build. Let me be transparent: change is coming, but our commitment to excellence is not."

Sarah from Marketing raised her hand. "What about redundancies?"`,
      readingContentCn: '会议室陷入沉默, 新任运营副总裁 Jonathan 走进来。他加入公司才六个月, 现在他要宣布将改变一切的消息。\n\n"感谢大家临时赶来。正如你们可能听说的, 董事会已批准与 Apex Industries 的合并, 下季度生效。"\n\n低语在会议室里蔓延。Jonathan 举起手。\n\n"我理解这种担忧。你们很多人想知道这对你们的职位、团队以及你们帮助建立的文化意味着什么。让我透明地说: 变化会到来, 但我们对卓越的承诺不会改变。"\n\n市场部的 Sarah 举手: "那冗余呢?"',
      aiContextInsight: '高压商业场景下的沟通需要清晰、共情与权威并存。',
      culturalTips: '在跨国公司中, 不确定性时期最需要透明沟通。',
      estimatedMinutes: 15,
    },
    2: {
      id: 13, storyId: 4, chapterNumber: 2,
      title: 'Cultural Conflicts', titleCn: '文化冲突',
      readingContentEn: `"Our north-star metric for the next four quarters is user activation, not vanity metrics, because retention follows genuine value delivery." Jonathan's statement was met with nods from some, frowns from others.

Marcus from Engineering leaned forward. "Marketing insists that the launch hinges on user delight; engineering counters that the underlying API simply cannot scale without compromising reliability."

"Thank you, Marcus. Marketing, can you respond?"

The CMO smiled tightly. "User delight is what differentiates us. We can't launch with a broken experience."

"I'm not suggesting we launch anything broken," Jonathan replied calmly. "I'm suggesting we prioritize fixes that affect activation. Reliability issues that don't impact new users can be addressed in phase two."`,
      readingContentCn: '"未来四个季度, 我们的北极星指标是用户激活, 而不是虚荣指标, 因为留存取决于是否真正提供了价值。"Jonathan 的话让一些人点头, 一些人皱眉。\n\n工程部的 Marcus 倾身向前: "市场部坚持认为发布的关键在于用户体验; 工程部反驳说, 底层 API 在不牺牲可靠性的前提下根本无法扩展。"\n\n"谢谢你, Marcus。市场部, 能回应一下吗?"\n\nCMO 紧绷地微笑: "用户体验是我们的差异化所在。我们不能带着糟糕的体验发布。"\n\n"我不是建议发布任何有问题的东西," Jonathan 平静地回答。"我建议优先解决影响激活的问题。不影响新用户的可靠性问题可以在第二阶段处理。"',
      aiContextInsight: '在并购场景中, 工程与市场的张力需要结构性解决。',
      culturalTips: '"Phase two" 是英美企业中常用的分阶段策略表达。',
      estimatedMinutes: 15,
    },
    3: {
      id: 14, storyId: 4, chapterNumber: 3,
      title: 'The Resolution', titleCn: '解决方案',
      readingContentEn: `"Here's what I propose," Jonathan said, sketching on the whiteboard. "We split the roadmap into three tiers. Tier one: features that directly affect activation. Tier two: reliability improvements that touch the customer experience. Tier three: internal tooling and scale."

Sarah nodded slowly. "And engineering will own tier one and two, while marketing will lead the launch strategy."

"Exactly. And we will hold a weekly cross-functional review to ensure alignment. No surprises."

Marcus spoke up. "I can commit to that. As long as the reliability work is recognized as critical, not as 'phase three afterthought'."

"Agreed. Let's formalize this and get it to the board by Friday."`,
      readingContentCn: '"这是我的提议," Jonathan 在白板上画图。"我们将路线图分为三个层级。第一层: 直接影响激活的功能。第二层: 触及客户体验的可靠性改进。第三层: 内部工具和扩展。"\n\nSarah 缓缓点头: "工程部将负责第一和第二层, 而市场部将主导发布策略。"\n\n"完全正确。我们将举行每周的跨职能评审, 确保一致。不再有意外。"\n\nMarcus 开口: "我可以承诺这一点。只要可靠性工作被视为关键, 而不是「第三阶段的事后考虑」。"\n\n"同意。让我们将其正式化, 周五前提交给董事会。"',
      aiContextInsight: '在危机中, 结构化的解决方案比即兴反应更有效。',
      culturalTips: '"Cross-functional review" 是西方企业决策的标准做法。',
      estimatedMinutes: 20,
    },
  },
  // === Luxury Hotel Etiquette ===
  5: {
    1: {
      id: 15, storyId: 5, chapterNumber: 1,
      title: 'Check-in', titleCn: '入住登记',
      readingContentEn: `The marble lobby of the Grand Meridian Hotel gleamed under crystal chandeliers. Mr. and Mrs. Thompson stepped out of the cab, slightly travel-worn after a 14-hour flight.

"Good evening, and welcome to the Grand Meridian." The concierge greeted them with a warm smile. "May I take your bags?"

"Thank you. We have a reservation under Thompson."

"Of course, Mr. Thompson. Let me check you in. Would you prefer a king bed or twin beds?"

"King, please. And if possible, a high floor."

"Absolutely. We have a beautiful corner room on the 18th floor with a view of the bay. Shall I upgrade you at no charge, as a welcome gift?"

Mr. Thompson's eyes widened. "Really? That's very generous."`,
      readingContentCn: 'Grand Meridian 酒店的大理石大堂在水晶吊灯下闪闪发光。Thompson 夫妇下了出租车, 经过 14 小时飞行后略显疲惫。\n\n"晚上好, 欢迎来到 Grand Meridian。"礼宾员带着温暖的微笑迎接他们。"我来帮您拿行李吗?"\n\n"谢谢。我们在 Thompson 名下有预订。"\n\n"当然, Thompson 先生。让我帮您办理入住。您喜欢大床房还是双床房?"\n\n"大床, 谢谢。如果可以的话, 楼层高一些。"\n\n"当然可以。我们 18 楼有一个漂亮的拐角房间, 可以看到海湾。作为欢迎礼物, 我免费为您升级好吗?"\n\nThompson 先生眼睛一亮: "真的吗?太慷慨了。"',
      aiContextInsight: '高端酒店入住的关键是周到与尊重。',
      culturalTips: '在豪华酒店, 礼宾员主动升级是常见的欢迎礼仪。',
      estimatedMinutes: 12,
    },
    2: {
      id: 16, storyId: 5, chapterNumber: 2,
      title: 'Concierge Service', titleCn: '礼宾服务',
      readingContentEn: `"Now that you're settled, may I recommend dinner?" The concierge, whose name tag read "Henri," handed them a leather-bound restaurant guide.

"Actually, we had something specific in mind," Mrs. Thompson said. "A friend mentioned a small Italian place—something authentic, not touristy."

"Ah, you mean Trattoria Lucia. Excellent choice. May I make a reservation for you? Eight o'clock?"

"That would be perfect. Thank you, Henri."

"Of course, madam. And shall I arrange a car?"

"No, we'll walk. We could use the fresh air after the flight."

"Very well. The walk will take about fifteen minutes. Just head east on Rue de la Paix until you reach the small piazza."`,
      readingContentCn: '"既然您已安顿好, 我可以推荐晚餐吗?"礼宾员, 名牌上写着 Henri, 递给他们一本皮面餐厅指南。\n\n"其实, 我们有具体想法," Thompson 太太说。"朋友提到一家小意大利餐厅——正宗的, 不是游客去的那种。"\n\n"啊, 您是说 Trattoria Lucia。绝佳的选择。我可以为您预订吗?八点?"\n\n"那太好了。谢谢, Henri。"\n\n"当然, 夫人。需要我安排一辆车吗?"\n\n"不用了, 我们想走走。飞行后我们需要新鲜空气。"\n\n"好的。步行大约需要十五分钟。沿 Rue de la Paix 向东走, 直到您到达小广场。"',
      aiContextInsight: '礼宾服务的高端体现是为客人提供本地化的推荐。',
      culturalTips: '高端酒店的礼宾员通常精通本地文化, 能给出独特建议。',
      estimatedMinutes: 12,
    },
    3: {
      id: 17, storyId: 5, chapterNumber: 3,
      title: 'Room Service', titleCn: '客房服务',
      readingContentEn: `At 7:30 the next morning, Mr. Thompson picked up the phone by the bed.

"Good morning, room service. How may I help you?"

"Good morning. I'd like to order breakfast for two, please."

"Of course, sir. We have a continental breakfast or a full English. Which would you prefer?"

"A full English, please. And could you bring it up in about 20 minutes?"

"Certainly. Would you like tea or coffee with that?"

"Coffee, please. Two cups."

"Excellent. I'll send it up right away. May I have your room number?"

"1802."

"Thank you, sir. Your breakfast will arrive in approximately 20 minutes."`,
      readingContentCn: '第二天早上 7:30, Thompson 先生拿起床边的电话。\n\n"早上好, 客房服务。我能帮您什么?"\n\n"早上好。我想点两人份的早餐。"\n\n"当然, 先生。我们有欧式早餐或英式全套。您想要哪个?"\n\n"英式全套, 谢谢。能在 20 分钟左右送上来吗?"\n\n"当然可以。您想要茶还是咖啡?"\n\n"咖啡, 谢谢。两杯。"\n\n"好的。我马上送上来。能告诉我您的房间号吗?"\n\n"1802。"\n\n"谢谢, 先生。您的早餐将在大约 20 分钟内到达。"',
      aiContextInsight: '客房服务的标准流程从问候到确认细节。',
      culturalTips: '"Room service" 是英美酒店的标配, 但每家酒店菜单不同。',
      estimatedMinutes: 15,
    },
  },
  // === Echoes in the Valley ===
  6: {
    1: {
      id: 18, storyId: 6, chapterNumber: 1,
      title: 'Lost in Florence', titleCn: '佛罗伦萨迷路',
      readingContentEn: `Tom stepped out of the train station and immediately felt his heart sink. Florence was beautiful, but he was utterly lost. He opened his phone, but the map wouldn't load.

"Excuse me," he said, tapping a woman carrying a baguette. "Could you help me? I'm trying to find the Hotel Brunelleschi."

"Of course! You're not far. Walk straight down Via Nazionale for about ten minutes. You'll pass a big church on your right—San Lorenzo. Keep going, and the hotel is just past the duomo."

"Thank you so much. Is it far to walk?"

"Not at all. Twenty minutes at most. And the views along the way are worth it."

Tom smiled. "Perfect. Grazie mille!"

"Prego! Enjoy your stay."`,
      readingContentCn: 'Tom 走出火车站, 立刻感到心沉了下去。佛罗伦萨很美, 但他完全迷路了。他打开手机, 但地图加载不出来。\n\n"打扰一下," 他轻拍一个拿着法棍的女士。"能帮我一下吗?我在找 Brunelleschi 酒店。"\n\n"当然!您不远。沿 Via Nazionale 直走大约十分钟。右边会经过一座大教堂——San Lorenzo。继续走, 酒店就在主教堂过去一点。"\n\n"非常感谢。步行很远吗?"\n\n"一点也不。最多二十分钟。沿途的风景值得一看。"\n\nTom 微笑: "完美。非常感谢!"\n\n"不客气!祝您入住愉快。"',
      aiContextInsight: '在意大利, 即使语言不通, 当地人通常很愿意帮忙。',
      culturalTips: '"Grazie" 和 "Prego" 是意大利语中最常用的感谢与回应。',
      estimatedMinutes: 12,
    },
    2: {
      id: 19, storyId: 6, chapterNumber: 2,
      title: 'Asking Directions', titleCn: '问路',
      readingContentEn: `"Excuse me, do you speak English?" Tom stopped a young man in a leather jacket near the Uffizi Gallery.

"A little. What do you need?"

"I'm looking for the Ponte Vecchio. Am I going the right way?"

"You're close, but you're walking away from it. Go back the way you came, take the second street on your left—that's Via dei Georgofili—and walk until you see the river. The bridge will be right there."

"Is there anything worth seeing along the way?"

"Absolutely. There's a tiny bookshop on the corner that has been open since the 1800s. Worth a peek."`,
      readingContentCn: '"打扰一下, 您会说英语吗?"Tom 在乌菲齐美术馆附近拦住一个穿皮夹克的年轻人。\n\n"会一点。您需要什么?"\n\n"我在找老桥 (Ponte Vecchio)。我走的方向对吗?"\n\n"您很近了, 但走反了。原路返回, 在第二个路口左转——那就是 Via dei Georgofili——一直走到看见河。桥就在那里。"\n\n"沿途有什么值得看的吗?"\n\n"当然。街角有一家从 1800 年代就营业的小书店。值得一看。"',
      aiContextInsight: '在陌生城市问路时, 加上 "Excuse me" 是基本礼貌。',
      culturalTips: '意大利人会主动推荐本地的小众景点, 这是文化的一部分。',
      estimatedMinutes: 12,
    },
    3: {
      id: 20, storyId: 6, chapterNumber: 3,
      title: 'Ordering Food', titleCn: '点餐',
      readingContentEn: `Hungry from all the walking, Tom ducked into a small trattoria. The waiter handed him a menu, but it was entirely in Italian.

"Mi dispiace, but I don't read Italian. Do you have an English menu?"

"Of course. Let me get you one. In the meantime, would you like something to drink?"

"Yes, a glass of Chianti, please."

"Excellent choice. I'll be right back with the menu."

After scanning the English menu, Tom decided on the cacio e pepe and a simple salad. The waiter returned, and Tom pointed at his choices.

"Great selection. The cacio e pepe is our signature. Anything else?"

"Just water, please. Sparkling if you have it."

"Of course. Coming right up."`,
      readingContentCn: '走累了, Tom 钻进一家小餐厅。服务员递给他菜单, 但全是意大利语。\n\n"不好意思, 我看不懂意大利语。你们有英文菜单吗?"\n\n"当然。让我去给您拿一份。同时, 您想喝点什么吗?"\n\n"好, 请给我一杯基安蒂 (Chianti)。"\n\n"绝佳的选择。我马上拿菜单回来。"\n\n扫过英文菜单后, Tom 决定点 cacio e pepe 和一份简单的沙拉。服务员回来了, Tom 指着他选好的菜。\n\n"很棒的选择。cacio e pepe 是我们的招牌。还有别的吗?"\n\n"只要水就好, 谢谢。如果有气泡水的话。"\n\n"当然。马上就来。"',
      aiContextInsight: '在意大利餐厅点餐时, 直接指出菜名比描述更高效。',
      culturalTips: '"Mi dispiace" 在意大利语中是 "对不起" 的意思, 道歉时很有用。',
      estimatedMinutes: 15,
    },
  },
}

// 词汇数据
export const vocabulary = {
  1: [
    { id: 'v1', word: 'diligence', phonetic: '/ˈdɪlɪdʒəns/', meaningCn: '勤奋, 细心', cefrLevel: 'B2' },
    { id: 'v2', word: 'mitigate', phonetic: '/ˈmɪtɪɡeɪt/', meaningCn: '减轻, 缓和', cefrLevel: 'B2' },
    { id: 'v3', word: 'trajectory', phonetic: '/trəˈdʒektəri/', meaningCn: '发展轨迹', cefrLevel: 'B2' },
    { id: 'v4', word: 'portfolio', phonetic: '/pɔːtˈfəʊliəʊ/', meaningCn: '作品集', cefrLevel: 'B2' },
    { id: 'v5', word: 'eloquent', phonetic: '/ˈeləkwənt/', meaningCn: '雄辩的', cefrLevel: 'B2' },
    { id: 'v6', word: 'meticulous', phonetic: '/məˈtɪkjələs/', meaningCn: '一丝不苟的', cefrLevel: 'C1' },
    { id: 'v7', word: 'resilient', phonetic: '/rɪˈzɪliənt/', meaningCn: '有韧性的', cefrLevel: 'B2' },
    { id: 'v8', word: 'ambiguous', phonetic: '/æmˈbɪɡjuəs/', meaningCn: '模棱两可的', cefrLevel: 'C1' },
  ],
  2: [
    { id: 'v9', word: 'orientation', phonetic: '/ˌɔːriənˈteɪʃn/', meaningCn: '迎新, 方向', cefrLevel: 'B1' },
    { id: 'v10', word: 'lecture', phonetic: '/ˈlektʃər/', meaningCn: '讲座, 演讲', cefrLevel: 'B1' },
    { id: 'v11', word: 'cognitive', phonetic: '/ˈkɒɡnətɪv/', meaningCn: '认知的', cefrLevel: 'B2' },
    { id: 'v12', word: 'methodology', phonetic: '/ˌmeθəˈdɒlədʒi/', meaningCn: '方法论', cefrLevel: 'B2' },
    { id: 'v13', word: 'collaborate', phonetic: '/kəˈlæbəreɪt/', meaningCn: '合作', cefrLevel: 'B1' },
  ],
  3: [
    { id: 'v14', word: 'latte', phonetic: '/ˈlɑːteɪ/', meaningCn: '拿铁', cefrLevel: 'A2' },
    { id: 'v15', word: 'cappuccino', phonetic: '/ˌkæpəˈtʃiːnəʊ/', meaningCn: '卡布奇诺', cefrLevel: 'A2' },
    { id: 'v16', word: 'oat', phonetic: '/əʊt/', meaningCn: '燕麦', cefrLevel: 'A2' },
    { id: 'v17', word: 'venti', phonetic: '/ˈventi/', meaningCn: '超大杯', cefrLevel: 'A2' },
    { id: 'v18', word: 'espresso', phonetic: '/eˈspresəʊ/', meaningCn: '浓缩咖啡', cefrLevel: 'A2' },
  ],
  4: [
    { id: 'v19', word: 'merger', phonetic: '/ˈmɜːdʒər/', meaningCn: '合并', cefrLevel: 'B2' },
    { id: 'v20', word: 'redundancy', phonetic: '/rɪˈdʌndənsi/', meaningCn: '冗余, 裁员', cefrLevel: 'B2' },
    { id: 'v21', word: 'roadmap', phonetic: '/ˈrəʊdmæp/', meaningCn: '路线图', cefrLevel: 'B2' },
    { id: 'v22', word: 'activation', phonetic: '/ˌæktɪˈveɪʃn/', meaningCn: '激活', cefrLevel: 'B2' },
  ],
  5: [
    { id: 'v23', word: 'concierge', phonetic: '/ˈkɒnsiːeəʒ/', meaningCn: '礼宾员', cefrLevel: 'B1' },
    { id: 'v24', word: 'reservation', phonetic: '/ˌrezəˈveɪʃn/', meaningCn: '预订', cefrLevel: 'A2' },
    { id: 'v25', word: 'amenity', phonetic: '/əˈmiːnəti/', meaningCn: '便利设施', cefrLevel: 'B1' },
  ],
  6: [
    { id: 'v26', word: 'wander', phonetic: '/ˈwɒndər/', meaningCn: '漫步', cefrLevel: 'A2' },
    { id: 'v27', word: 'treatoria', phonetic: '/trəˈtɔːriə/', meaningCn: '小餐厅', cefrLevel: 'A2' },
    { id: 'v28', word: 'cathedral', phonetic: '/kəˈθiːdrəl/', meaningCn: '大教堂', cefrLevel: 'B1' },
  ],
}

// 按 storyId 获取章节列表
export function getChapterListForStory(storyId) {
  const storyChapters = chapters[storyId] || {}
  return Object.values(storyChapters).sort((a, b) => a.chapterNumber - b.chapterNumber)
}

// 获取单个章节
export function getChapterById(storyId, chapterId) {
  const storyChapters = chapters[storyId] || {}
  // 兼容 chapterId 可能是数字 ID 或 chapterNumber
  return storyChapters[chapterId] || Object.values(storyChapters).find(c => c.id === Number(chapterId) || c.chapterNumber === Number(chapterId))
}

// 按 storyId 获取词汇
export function getVocabularyForStory(storyId) {
  return vocabulary[storyId] || []
}

export default {
  stories,
  chapters,
  vocabulary,
  getChapterListForStory,
  getChapterById,
  getVocabularyForStory,
}