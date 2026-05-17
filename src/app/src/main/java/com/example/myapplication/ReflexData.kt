package com.example.myapplication

import java.util.Locale

object ReflexData {

    // A map to hold all questions, structured by Topic -> Level -> Questions
    private val allQuestions = mapOf(
        "Chủ đề Gia đình" to mapOf(
            "Beginner" to listOf(
                "Do you have any brothers or sisters?",
                "What is your mother's name?",
                "Do you live with your parents?",
                "How many people are in your family?",
                "Who do you love the most in your family?"
            ),
            "Intermediate" to listOf(
                "Who are you closest to in your family and why?",
                "Describe a typical weekend with your family.",
                "Do you look more like your mother or your father?",
                "What is your favorite childhood memory with your family?",
                "How often do you have family gatherings?"
            ),
            "Advanced" to listOf(
                "How has the concept of family changed in your country over the years?",
                "Do you think it is better to live in a nuclear family or an extended family?",
                "What values did your parents teach you that you want to pass on to your children?",
                "Discuss the importance of family support in achieving personal goals.",
                "How do you resolve conflicts within your family?"
            )
        ),
        "Chủ đề Động vật" to mapOf(
            "Beginner" to listOf("Do you like animals?", "What is your favorite animal?", "Do you have a pet?", "Are you afraid of dogs?", "Have you ever seen a lion?"),
            "Intermediate" to listOf("If you could be any animal, what would you be and why?", "Should people keep wild animals as pets? Why or why not?", "Tell me about an interesting animal you learned about.", "What can we do to protect endangered animals?", "Do you think zoos are good or bad for animals?"),
            "Advanced" to listOf("Discuss the moral implications of using animals for scientific research.", "How does the extinction of one species affect an entire ecosystem?", "What is your stance on hunting for sport?", "Debate the effectiveness of animal conservation efforts worldwide.", "What role do animals play in the culture of your country?")
        ),
        "Chủ đề Đồ ăn & Uống" to mapOf(
            "Beginner" to listOf("What is your favorite food?", "Do you like coffee or tea?", "What did you eat for breakfast today?", "Can you cook?", "Do you like spicy food?"),
            "Intermediate" to listOf("Describe a traditional dish from your country.", "Do you prefer cooking at home or eating out? Why?", "Tell me about the most memorable meal you have ever had.", "What are some healthy eating habits?", "Is fast food popular in your country?"),
            "Advanced" to listOf("How has globalization influenced the food we eat?", "Discuss the importance of a balanced diet for a healthy lifestyle.", "What are your thoughts on vegetarianism or veganism?", "How can we solve the problem of food waste?", "Talk about the connection between food, culture, and identity.")
        ),
        "Chủ đề Du lịch" to mapOf(
            "Beginner" to listOf("Do you like to travel?", "Where do you want to go on your next vacation?", "Have you ever been on a plane?", "Do you prefer the beach or the mountains?", "What do you usually pack in your suitcase?"),
            "Intermediate" to listOf("What is the best place you have ever visited? Describe it.", "Do you prefer traveling alone or with a group? Why?", "Tell me about a travel experience that went wrong.", "What are the benefits of traveling?", "How do you plan for a trip?"),
            "Advanced" to listOf("How does travel broaden the mind and change one's perspective?", "Discuss the pros and cons of tourism for a country's economy and local culture.", "What is your opinion on ecotourism and responsible travel?", "If you could travel back in time, where and when would you go?", "Describe your dream journey around the world.")
        ),
        "Chủ đề Công nghệ" to mapOf(
            "Beginner" to listOf("Do you have a smartphone?", "Do you like video games?", "How often do you use a computer?", "What is your favorite app?", "Do you use social media?"),
            "Intermediate" to listOf("How has technology changed your daily life in the last 5 years?", "What do you think is the most useful invention?", "What are the disadvantages of being too dependent on technology?", "Do you prefer reading e-books or physical books?", "How do you stay safe online?"),
            "Advanced" to listOf("Discuss the ethical implications of artificial intelligence.", "How can technology help solve global problems like climate change?", "What is your opinion on data privacy in the digital age?", "Will robots take over most human jobs in the future? Justify your answer.", "Debate the impact of social media on mental health and society.")
        ),
        "Chủ đề Khoa học" to mapOf(
            "Beginner" to listOf("Do you like science?", "What is your favorite planet?", "Why is the sky blue?", "Do you enjoy science fiction movies?", "What is one science fact you know?"),
            "Intermediate" to listOf("What scientific discovery do you think is the most important?", "If you could be a scientist, what would you study?", "Talk about the importance of space exploration.", "What are some ways to protect our environment?", "Do you believe there is life on other planets?"),
            "Advanced" to listOf("Discuss the conflict between science and religion.", "What are the ethical considerations of genetic engineering?", "How can science literacy improve society?", "Should there be limits on scientific research? Why or why not?", "Explain a complex scientific concept you understand in simple terms.")
        ),
        "Chủ đề Thể thao" to mapOf(
            "Beginner" to listOf("What is your favorite sport?", "Do you play any sports?", "Who is your favorite athlete?", "Do you prefer watching sports or playing them?", "Is football (soccer) popular in your country?"),
            "Intermediate" to listOf("What are the benefits of playing sports regularly?", "Describe the rules of your favorite sport.", "Do you think professional athletes are paid too much?", "Talk about a memorable sporting event you watched.", "What qualities make a good team player?"),
            "Advanced" to listOf("Discuss the issue of doping and cheating in professional sports.", "What is the role of sports in promoting international unity and understanding?", "Debate whether college athletes should be paid.", "How do sports impact a country's national identity and pride?", "Analyze the business side of professional sports.")
        ),
        "Chủ đề Âm nhạc" to mapOf(
            "Beginner" to listOf("What kind of music do you like?", "Who is your favorite singer or band?", "Can you play a musical instrument?", "Do you listen to music when you study?", "How does music make you feel?"),
            "Intermediate" to listOf("Describe your favorite song and what it means to you.", "How has your taste in music changed over the years?", "Do you think music videos are important for a song?", "Talk about a live concert you have attended.", "What role does music play in your country's culture?"),
            "Advanced" to listOf("Discuss how technology has changed the music industry.", "Analyze the lyrics of a song that has a deep social or political message.", "Is it more important for a song to have a good melody or meaningful lyrics?", "Debate the effects of music piracy and streaming services.", "How can music be used as a form of therapy?")
        ),
        "Chủ đề Nghệ thuật" to mapOf(
            "Beginner" to listOf("Do you like art?", "Have you ever been to an art gallery?", "What colors do you like?", "Can you draw or paint?", "Who is your favorite artist?"),
            "Intermediate" to listOf("What is your favorite style of art?", "Describe a painting or sculpture you admire.", "Do you think art is important in education?", "What is the difference between art and design?", "How does art reflect culture?"),
            "Advanced" to listOf("Discuss the statement: 'Art should be beautiful.'", "What is the role of the artist in society?", "Debate the value of abstract art versus representational art.", "How has the definition of art changed over time?", "Analyze the relationship between art and money.")
        ),
        "Chủ đề Lịch sử" to mapOf(
            "Beginner" to listOf("Are you interested in history?", "Who is a famous person from your country's history?", "Have you ever visited a historical museum?", "What is an important historical event you know?", "Do you like watching historical movies?"),
            "Intermediate" to listOf("If you could meet any historical figure, who would it be and why?", "What period in history do you find most interesting?", "Why is it important to learn from the past?", "Describe a major turning point in your country's history.", "Do you think history is written by the victors?"),
            "Advanced" to listOf("How can we avoid repeating the mistakes of the past?", "Discuss the impact of a specific historical event on the modern world.", "Analyze the causes and effects of a major war or revolution.", "To what extent is history objective?", "Debate the preservation of historical monuments versus modern development.")
        ),
        "Chủ đề Địa lý" to mapOf(
            "Beginner" to listOf("Which country do you want to visit?", "What is the capital city of your country?", "Do you live in a city or the countryside?", "What is the weather like today?", "Can you name a famous river or mountain?"),
            "Intermediate" to listOf("Describe the geography of your home region.", "What are the effects of climate change on our planet?", "How does geography influence a country's culture and economy?", "Talk about a natural wonder you would like to see.", "What are the differences between urban and rural life?"),
            "Advanced" to listOf("Discuss the challenges of sustainable development in developing countries.", "Analyze the causes and consequences of urbanization.", "How do geographical features shape political boundaries and conflicts?", "Debate the effectiveness of international environmental agreements.", "Explain the concept of globalization from a geographical perspective.")
        ),
        "Chủ đề Kinh doanh" to mapOf(
            "Beginner" to listOf("Do you work or are you a student?", "Do you like shopping?", "What did you buy recently?", "Do you prefer to save money or spend it?", "What does it mean to be a customer?"),
            "Intermediate" to listOf("What makes a good advertisement?", "What are the qualities of a successful entrepreneur?", "Do you think online shopping will completely replace physical stores?", "Talk about a small business you admire.", "What is customer service and why is it important?"),
            "Advanced" to listOf("Discuss the social responsibilities of large corporations.", "Analyze the impact of e-commerce on the global economy.", "What is your opinion on the gig economy (e.g., Uber, Grab)?", "Debate the pros and cons of capitalism.", "How can businesses promote ethical practices?")
        ),
        "Chủ đề Thiên nhiên" to mapOf(
            "Beginner" to listOf("Do you like nature?", "What is your favorite season?", "Do you like walking in the forest?", "Have you ever been to a national park?", "What is your favorite flower?"),
            "Intermediate" to listOf("Describe a beautiful natural place you have visited.", "What are some environmental problems in your area?", "Why is it important to protect nature?", "How can we reduce our use of plastic?", "What activities do you enjoy doing in nature?"),
            "Advanced" to listOf("Discuss the relationship between human activity and natural disasters.", "Analyze the concept of biodiversity and its importance for the planet.", "What role should governments play in environmental conservation?", "Debate the use of renewable energy sources versus fossil fuels.", "How can individuals contribute to a more sustainable future?")
        ),
        "Chủ đề Văn hóa" to mapOf(
            "Beginner" to listOf("What is a special holiday in your country?", "What is your country's traditional food?", "Do you like traditional music?", "What is a traditional custom in your family?", "Can you speak any other languages?"),
            "Intermediate" to listOf("How is your culture different from other cultures you know?", "Describe a cultural festival or celebration in your country.", "Why is it important to preserve cultural heritage?", "What do you think is the most interesting aspect of your culture?", "How does culture influence people's behavior and identity?"),
            "Advanced" to listOf("Discuss the concept of cultural appropriation.", "How does globalization affect cultural diversity?", "Analyze the relationship between language and culture.", "Debate the pros and cons of multiculturalism in a society.", "What is the role of art and literature in shaping a nation's culture?")
        ),
        "Chủ đề Công việc" to mapOf(
            "Beginner" to listOf("What do you do?", "Do you like your job?", "Where do you work?", "What job do you want in the future?", "Is your job difficult?"),
            "Intermediate" to listOf("What are the most important skills for your job?", "Describe a typical day at your work.", "What do you like and dislike about your job?", "What is your dream job?", "How do you handle stress at work?"),
            "Advanced" to listOf("Discuss the concept of work-life balance and its importance.", "How do you think automation will affect the future of work in your field?", "What is more important: job satisfaction or a high salary?", "Debate the pros and cons of working remotely versus working in an office.", "What advice would you give someone starting a career in your field?")
        ),
        "Chủ đề Gia đình Mở rộng" to mapOf(
            "Beginner" to listOf("Do you have many cousins?", "Do you often visit your grandparents?", "Who is your favorite relative?", "What is an aunt or uncle?", "Do you have a big or small extended family?"),
            "Intermediate" to listOf("What is the role of grandparents in a family?", "Describe a family reunion or gathering.", "How do you keep in touch with your relatives who live far away?", "What are the advantages of having a large extended family?", "Tell me about a tradition your extended family has."),
            "Advanced" to listOf("Discuss the changing roles and responsibilities within extended families in modern society.", "Analyze the economic and social support systems provided by extended families.", "What are the challenges of living in a multi-generational household?", "Compare and contrast family structures in your culture with another.", "How does the concept of 'family' extend beyond blood relations in your culture?")
        ),
        "Chủ đề Giải trí" to mapOf(
            "Beginner" to listOf("What do you do for fun?", "Do you like watching movies?", "What is your favorite TV show?", "Do you read books for pleasure?", "What games do you like to play?"),
            "Intermediate" to listOf("What is your favorite hobby and why do you enjoy it?", "Do you prefer active hobbies or relaxing hobbies?", "Describe a fun weekend you recently had.", "How has the internet changed how we entertain ourselves?", "Do you think it's important to have hobbies?"),
            "Advanced" to listOf("Discuss the impact of streaming services (like Netflix) on the film and TV industry.", "Analyze the role of entertainment in society.", "Debate whether violent video games contribute to real-life violence.", "What is your opinion on celebrity culture?", "How can we find a healthy balance between entertainment and other responsibilities?")
        ),
        "Chủ đề Sức khỏe" to mapOf(
            "Beginner" to listOf("Do you exercise?", "What do you do to stay healthy?", "Do you eat a lot of vegetables?", "How many hours do you sleep at night?", "Have you ever broken a bone?"),
            "Intermediate" to listOf("What are some common health problems in your country?", "Describe a healthy lifestyle.", "Do you think mental health is as important as physical health?", "What are the effects of stress on health?", "How can we encourage young people to be more active?"),
            "Advanced" to listOf("Discuss the pros and cons of your country's healthcare system.", "What is your opinion on alternative medicine (like acupuncture or homeopathy)?", "Debate the ethics of mandatory vaccination.", "How does diet impact long-term health and aging?", "Analyze the social and economic factors that contribute to health inequalities.")
        ),
        "Chủ đề Mua sắm" to mapOf(
            "Beginner" to listOf("Do you like shopping?", "Where do you usually buy clothes?", "What is your favorite store?", "Do you prefer shopping online or in-store?", "How much does a bottle of water cost in your city?"),
            "Intermediate" to listOf("What are the pros and cons of online shopping?", "How do you decide what to buy?", "Talk about a time you got a good bargain.", "Do you think advertising influences your shopping choices?", "What is the difference between 'cheap' and 'affordable'?"),
            "Advanced" to listOf("Discuss the environmental impact of fast fashion.", "Analyze the psychology of consumer behavior.", "What are your thoughts on materialism and consumer culture?", "Debate the effectiveness of advertising regulations.", "How has the concept of 'shopping' evolved with technology?")
        ),
        "Chủ đề Giáo dục" to mapOf(
            "Beginner" to listOf("Are you a student?", "What is your favorite subject?", "Do you like your school/university?", "How do you get to school?", "What do you want to learn in the future?"),
            "Intermediate" to listOf("What makes a good teacher?", "Do you prefer studying alone or in a group?", "Describe your ideal learning environment.", "What are the advantages and disadvantages of online education?", "How can we make learning more fun and engaging?"),
            "Advanced" to listOf("Discuss the purpose of education: is it for personal growth or for getting a good job?", "Analyze the strengths and weaknesses of the education system in your country.", "Debate the role of standardized testing in schools.", "What is your opinion on lifelong learning?", "How should schools prepare students for the jobs of the future?")
        ),
        "Chủ đề Môi trường" to mapOf(
            "Beginner" to listOf("Do you recycle?", "How can we save water?", "Do you think pollution is a problem?", "What is your favorite animal?", "Why are trees important?"),
            "Intermediate" to listOf("What are the main environmental issues in your country?", "What can individuals do to help protect the environment?", "Describe the effects of global warming.", "Do you think renewable energy is the future?", "Talk about an experience you had in nature."),
            "Advanced" to listOf("Discuss the economic challenges of transitioning to a green economy.", "Analyze the political obstacles to international climate agreements.", "Debate the responsibility of developed countries versus developing countries in fighting climate change.", "What is the most effective way to combat plastic pollution?", "How can we balance economic development with environmental protection?")
        ),
        "Chủ đề Xã hội" to mapOf(
            "Beginner" to listOf("Do you have many friends?", "Do you like living in your city?", "What are some rules in your school or workplace?", "Do you use social media like Facebook or Instagram?", "What do people do for fun in your community?"),
            "Intermediate" to listOf("What makes a good friend?", "Describe a social problem in your community.", "What are the pros and cons of social media?", "How can we build stronger communities?", "Do you think it is important to follow traditions?"),
            "Advanced" to listOf("Discuss the issue of income inequality in society.", "Analyze the impact of social media on political discourse.", "What is the role of government in solving social problems?", "Debate the balance between individual freedom and social responsibility.", "How can we promote tolerance and understanding between different social groups?")
        )
    )

    fun getReflexQuestions(topic: String, level: String): List<String> {
        val normalizedLevel = when {
            level.lowercase(Locale.ROOT).contains("nâng cao") -> "Advanced"
            level.lowercase(Locale.ROOT).contains("trung bình") -> "Intermediate"
            else -> "Beginner"
        }

        // Get questions for the specific topic and level
        val questions = allQuestions[topic]?.get(normalizedLevel)

        // Fallback to generic questions if specific ones don't exist
        return questions ?: getGenericQuestions(topic.replace("Chủ đề ", ""), normalizedLevel)
    }

    private fun getGenericQuestions(topic: String, level: String): List<String> {
        return when (level) {
            "Advanced" -> listOf(
                "What are the major challenges related to $topic today?",
                "How do you think $topic will evolve in the future?",
                "Discuss the impact of $topic on society.",
                "What is your controversial opinion about $topic?",
                "If you could change one thing about $topic, what would it be?"
            )
            "Intermediate" -> listOf(
                "Why do you think $topic is important?",
                "Describe your experience with $topic.",
                "What are the pros and cons of $topic?",
                "How does $topic affect your daily life?",
                "Tell me a story related to $topic."
            )
            else -> listOf( // Beginner
                "Do you like $topic?",
                "What is your favorite thing about $topic?",
                "How often do you think about $topic?",
                "Is $topic popular in your country?",
                "Tell me something simple about $topic."
            )
        }
    }
}
