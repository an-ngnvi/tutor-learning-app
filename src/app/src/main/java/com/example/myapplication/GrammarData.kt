package com.example.myapplication

import java.util.Locale

object GrammarData {

    data class GrammarLesson(val title: String, val content: String)

    // A map to hold all lessons, structured by Topic -> Level -> Lesson
    private val allLessons = mapOf(
        "Chủ đề Gia đình" to mapOf(
            "Beginner" to GrammarLesson("Gia đình (Cơ bản)",
                "1. Giới thiệu thành viên: 'This is my mother', 'These are my parents'.\n" +
                        "2. Động từ 'Have/Has': I have a brother, She has a sister.\n" +
                        "3. Tính từ sở hữu: My, Your, His, Her, Our, Their.\n" +
                        "4. Câu hỏi 'Who': Who is he? Who are they?\n" +
                        "5. Hỏi tuổi: How old is your father? He is 50 years old."),
            "Intermediate" to GrammarLesson("Gia đình (Trung cấp)",
                "1. Sở hữu cách (Genitive 's): My father's car, My parents' house.\n" +
                        "2. So sánh trong gia đình: She is older than me, He is the youngest.\n" +
                        "3. Cụm động từ (Phrasal Verbs): Grow up (lớn lên), Bring up (nuôi nấng).\n" +
                        "4. Cấu trúc 'Look like': You look like your mother.\n" +
                        "5. Get along with: Hòa thuận với ai."),
            "Advanced" to GrammarLesson("Gia đình (Nâng cao)",
                "1. Mệnh đề quan hệ (Relative Clauses): My uncle, who lives in US, is coming.\n" +
                        "2. Cấu trúc nhấn mạnh (Cleft sentences): It was my father who built this.\n" +
                        "3. Đảo ngữ (Inversion): Rarely do we fight.\n" +
                        "4. Thành ngữ (Idioms): Black sheep (cừu đen), Flesh and blood (máu mủ).\n" +
                        "5. Wish / If only: I wish I had spent more time with grandma.")
        ),
        "Chủ đề Động vật" to mapOf(
            "Beginner" to GrammarLesson("Động vật (Cơ bản)",
                "1. Danh từ số nhiều: Cat -> Cats, Fish -> Fish (bất quy tắc).\n" +
                        "2. Động từ khuyết thiếu Can/Can't: Birds can fly. Fish can't walk.\n" +
                        "3. Cấu trúc Like + Noun: I like dogs. She likes cats.\n" +
                        "4. Cấu trúc There is/There are: There is a lion. There are two tigers.\n" +
                        "5. Tính từ mô tả: It is big. The rabbit is fast."),
            "Intermediate" to GrammarLesson("Động vật (Trung cấp)",
                "1. So sánh hơn/nhất: A cheetah is faster than a lion.\n" +
                        "2. Hiện tại tiếp diễn (Mô tả hành động): The dog is running.\n" +
                        "3. Câu điều kiện loại 1: If it sees you, it will run away.\n" +
                        "4. Danh từ tập hợp (Collective Nouns): A flock of birds, A herd of cows.\n" +
                        "5. Giới từ chỉ nơi chốn: In the jungle, On the farm."),
            "Advanced" to GrammarLesson("Động vật (Nâng cao)",
                "1. Câu bị động (Passive voice): The mouse was eaten by the cat.\n" +
                        "2. Phân từ (Participles) như tính từ: A sleeping lion, A barking dog.\n" +
                        "3. Cấu trúc nhượng bộ: Despite being small, ants are strong.\n" +
                        "4. Đảo ngữ phủ định: Never have I seen a tiger in real life.\n" +
                        "5. Động từ nguyên mẫu hoàn thành: The dinosaur is believed to have lived long ago.")
        ),
        "Chủ đề Đồ ăn & Uống" to mapOf(
            "Beginner" to GrammarLesson("Đồ ăn (Cơ bản)",
                "1. Danh từ đếm được/không đếm được: Apple (đếm được), Water (không đếm được).\n" +
                        "2. Some/Any: I want some rice. Do you have any milk?\n" +
                        "3. Like/Love/Hate + V-ing: I like eating pizza.\n" +
                        "4. Mạo từ A/An: An apple, A banana.\n" +
                        "5. Cấu trúc mời: Do you want...? Would you like...?"),
            "Intermediate" to GrammarLesson("Đồ ăn (Trung cấp)",
                "1. Lời mời lịch sự (Would like): I would like a menu, please.\n" +
                        "2. Từ chỉ định lượng: A bottle of water, A slice of bread.\n" +
                        "3. Tính từ chỉ vị giác: Spicy, Sour, Salty, Bitter, Sweet.\n" +
                        "4. How much/How many: How much sugar? How many eggs?\n" +
                        "5. Prefer... to...: I prefer tea to coffee."),
            "Advanced" to GrammarLesson("Đồ ăn (Nâng cao)",
                "1. Câu bị động trong công thức: The onions are chopped finely.\n" +
                        "2. Cụm từ định lượng phức tạp: A pinch of salt, A dash of pepper.\n" +
                        "3. Mệnh đề trạng ngữ chỉ thời gian: Before eating, After cooking.\n" +
                        "4. Động từ chỉ giác quan: It tastes like chicken. It smells good.\n" +
                        "5. So sánh kép: The fresher, the better (Càng tươi càng tốt).")
        ),
        "Chủ đề Du lịch" to mapOf(
            "Beginner" to GrammarLesson("Du lịch (Cơ bản)",
                "1. Câu hỏi 'Where': Where is the hotel? Where is the bathroom?\n" +
                        "2. Tương lai gần (Be going to): I am going to visit Paris.\n" +
                        "3. Giới từ chỉ phương tiện: By bus, By plane, On foot.\n" +
                        "4. Cấu trúc 'Want to': I want to travel.\n" +
                        "5. Hỏi giờ tàu xe: What time does the train leave?"),
            "Intermediate" to GrammarLesson("Du lịch (Trung cấp)",
                "1. Hiện tại hoàn thành (Kinh nghiệm): I have been to Japan twice.\n" +
                        "2. Lời khuyên (Should): You should visit Hoi An.\n" +
                        "3. Quá khứ đơn (Kể chuyện): I went there last year.\n" +
                        "4. Giới từ chỉ địa điểm: At the airport, In the hotel.\n" +
                        "5. Câu hỏi đuôi: It's beautiful, isn't it?"),
            "Advanced" to GrammarLesson("Du lịch (Nâng cao)",
                "1. Câu điều kiện loại 2/3: If I had money, I would travel more.\n" +
                        "2. Câu ước (Wish): I wish I were in Bali right now.\n" +
                        "3. Tương lai hoàn thành: I will have arrived by 8 PM.\n" +
                        "4. Đảo ngữ chỉ địa điểm: Nowhere is as beautiful as Vietnam.\n" +
                        "5. Phân từ rút gọn: Located on the hill, the hotel offers a view.")
        ),
        "Chủ đề Công nghệ" to mapOf(
            "Beginner" to GrammarLesson("Công nghệ (Cơ bản)",
                "1. Hiện tại đơn (Thói quen): I use my phone daily.\n" +
                        "2. Can/Can't (Kỹ năng): I can use a computer.\n" +
                        "3. Câu mệnh lệnh (Hướng dẫn): Click here. Press enter.\n" +
                        "4. Tính từ sở hữu: My laptop, Your password.\n" +
                        "5. Giới từ 'On': On the internet, On the screen."),
            "Intermediate" to GrammarLesson("Công nghệ (Trung cấp)",
                "1. Câu bị động (Quy trình): Phones are made in China.\n" +
                        "2. So sánh hơn: Laptops are faster than tablets.\n" +
                        "3. Infinitive chỉ mục đích: Click to save.\n" +
                        "4. Danh động từ (Gerunds): I enjoy coding.\n" +
                        "5. Used to (cho công dụng): It is used to take photos."),
            "Advanced" to GrammarLesson("Công nghệ (Nâng cao)",
                "1. Tương lai hoàn thành: AI will have changed life by 2050.\n" +
                        "2. Mệnh đề trạng ngữ: While downloading, do not turn off.\n" +
                        "3. Modal Perfect: You could have saved the file.\n" +
                        "4. Mệnh đề quan hệ xác định: The app that I use is free.\n" +
                        "5. Cấu trúc phức hợp: The more technology advances, the easier life gets.")
        ),
        "Chủ đề Khoa học" to mapOf(
            "Beginner" to GrammarLesson("Khoa học (Cơ bản)",
                "1. Hiện tại đơn (Sự thật hiển nhiên): Water boils at 100 degrees.\n" +
                        "2. Màu sắc và Hình dáng: The sun is round and yellow.\n" +
                        "3. Giới từ chỉ vị trí: The stars are in the sky.\n" +
                        "4. Động từ 'Need': Plants need water.\n" +
                        "5. Cấu trúc 'Made of': It is made of glass."),
            "Intermediate" to GrammarLesson("Khoa học (Trung cấp)",
                "1. Câu điều kiện loại 0 (Sự thật): If you heat ice, it melts.\n" +
                        "2. Động từ khuyết thiếu phỏng đoán: It might rain tomorrow.\n" +
                        "3. So sánh nhất: Jupiter is the biggest planet.\n" +
                        "4. Câu bị động: The experiment was conducted yesterday.\n" +
                        "5. Because/So (Nguyên nhân/Kết quả): Because it rained, the ground is wet."),
            "Advanced" to GrammarLesson("Khoa học (Nâng cao)",
                "1. Passive with Modals: Experiments must be conducted carefully.\n" +
                        "2. Cụm từ chỉ nguyên nhân: Due to, Because of, As a result of.\n" +
                        "3. Mệnh đề quan hệ rút gọn: The gas released is toxic.\n" +
                        "4. Cấu trúc giả định: Suppose that there is life on Mars.\n" +
                        "5. Đảo ngữ với trạng từ: Scarcely had the reaction started when...")
        ),
        "Chủ đề Thể thao" to mapOf(
            "Beginner" to GrammarLesson("Thể thao (Cơ bản)",
                "1. Động từ đi kèm (Collocations): Play football, Go swimming, Do yoga.\n" +
                        "2. Can (Khả năng): I can swim. I can't dance.\n" +
                        "3. Hiện tại tiếp diễn: He is kicking the ball.\n" +
                        "4. Like + V-ing: I like playing tennis.\n" +
                        "5. Let's (Rủ rê): Let's play soccer."),
            "Intermediate" to GrammarLesson("Thể thao (Trung cấp)",
                "1. Quá khứ đơn: Who won the match yesterday?\n" +
                        "2. Trạng từ chỉ cách thức: He runs quickly. She plays well.\n" +
                        "3. So sánh hơn: He is stronger than me.\n" +
                        "4. Động từ khuyết thiếu (Luật lệ): You must not touch the ball with hands.\n" +
                        "5. Go + V-ing: We went hiking last week."),
            "Advanced" to GrammarLesson("Thể thao (Nâng cao)",
                "1. Cụm động từ (Phrasal Verbs): Warm up, Give up, Work out.\n" +
                        "2. Câu tường thuật: The coach said we had to train harder.\n" +
                        "3. Câu bị động: The goal was scored by Ronaldo.\n" +
                        "4. Tương lai tiếp diễn: This time tomorrow, I will be playing tennis.\n" +
                        "5. Cấu trúc 'It takes': It takes years to become a pro.")
        ),
        "Chủ đề Âm nhạc" to mapOf(
            "Beginner" to GrammarLesson("Âm nhạc (Cơ bản)",
                "1. Like + V-ing: I like listening to music.\n" +
                        "2. Wh-questions: What kind of music do you like?\n" +
                        "3. Trạng từ chỉ tần suất: I always listen to pop.\n" +
                        "4. Can (Nhạc cụ): Can you play the guitar?\n" +
                        "5. Sở hữu: My favorite song is..."),
            "Intermediate" to GrammarLesson("Âm nhạc (Trung cấp)",
                "1. Used to: I used to play the piano.\n" +
                        "2. Mệnh đề quan hệ: The song which I like best is 'Hello'.\n" +
                        "3. Quá khứ tiếp diễn: I was listening when you called.\n" +
                        "4. So sánh: This song is better than that one.\n" +
                        "5. Make vs Do: Make music (Tạo ra), Do a performance (Biểu diễn)."),
            "Advanced" to GrammarLesson("Âm nhạc (Nâng cao)",
                "1. Cụm phân từ: Listening to music, I feel relaxed.\n" +
                        "2. Thể giả định: I suggest he practice more.\n" +
                        "3. Câu chẻ (Cleft sentences): It was the melody that captivated me.\n" +
                        "4. Trật tự tính từ: A beautiful old wooden violin.\n" +
                        "5. Đảo ngữ: Little did she know she would become a star.")
        ),
        "Chủ đề Nghệ thuật" to mapOf(
            "Beginner" to GrammarLesson("Nghệ thuật (Cơ bản)",
                "1. Màu sắc và Hình khối: It is red. It is a circle.\n" +
                        "2. There is/There are: There is a painting on the wall.\n" +
                        "3. Giới từ chỉ vị trí: In the picture, On the left.\n" +
                        "4. Tính từ mô tả: Beautiful, Colorful, Ugly.\n" +
                        "5. Động từ Draw/Paint: I draw with a pencil."),
            "Intermediate" to GrammarLesson("Nghệ thuật (Trung cấp)",
                "1. Giới từ phức: In the background, In the foreground.\n" +
                        "2. Động từ liên kết (Linking verbs): It looks real. It seems sad.\n" +
                        "3. Câu bị động: It was painted by Picasso.\n" +
                        "4. So sánh bằng: It is as beautiful as a photo.\n" +
                        "5. Tính từ đuôi -ed/-ing: I am interested / It is interesting."),
            "Advanced" to GrammarLesson("Nghệ thuật (Nâng cao)",
                "1. Danh từ trừu tượng: Beauty, Creativity, Perspective.\n" +
                        "2. Động từ khuyết thiếu suy luận: It must be a masterpiece.\n" +
                        "3. Ngôn ngữ phê bình: The composition is balanced.\n" +
                        "4. Mô tả phức tạp: Depicting a war scene, the painting evokes sadness.\n" +
                        "5. Câu nhấn mạnh: What I like about this is the color.")
        ),
        "Chủ đề Lịch sử" to mapOf(
            "Beginner" to GrammarLesson("Lịch sử (Cơ bản)",
                "1. Quá khứ đơn (To be): He was a king. They were soldiers.\n" +
                        "2. Cách đọc Năm: In 1990 (nineteen ninety).\n" +
                        "3. Động từ quy tắc (-ed): Lived, Worked, Died.\n" +
                        "4. Từ chỉ thời gian: Yesterday, Last year, Ago.\n" +
                        "5. Giới từ thời gian: In the 19th century."),
            "Intermediate" to GrammarLesson("Lịch sử (Trung cấp)",
                "1. Quá khứ tiếp diễn: People were fighting when...\n" +
                        "2. Mệnh đề While/When: While he was ruling, war broke out.\n" +
                        "3. Used to (Thói quen quá khứ): People used to travel by horse.\n" +
                        "4. Quá khứ đơn (Bất quy tắc): Went, Saw, Built.\n" +
                        "5. Mốc thời gian: During the war, Before the revolution."),
            "Advanced" to GrammarLesson("Lịch sử (Nâng cao)",
                "1. Quá khứ hoàn thành: The war had ended before he was born.\n" +
                        "2. Thì tường thuật: It is said that he was brave.\n" +
                        "3. Câu bị động (Quá khứ): The castle was built in 1800.\n" +
                        "4. Đảo ngữ thời gian: No sooner had the king died than...\n" +
                        "5. Cấu trúc 'Would' cho thói quen quá khứ: He would often visit the poor.")
        ),
        "Chủ đề Địa lý" to mapOf(
            "Beginner" to GrammarLesson("Địa lý (Cơ bản)",
                "1. Phương hướng: North, South, East, West.\n" +
                        "2. So sánh nhất: The biggest ocean, The highest mountain.\n" +
                        "3. Giới từ 'In/On': In Vietnam, On Earth.\n" +
                        "4. There is/are: There are many rivers.\n" +
                        "5. Hỏi địa điểm: Where is Hanoi?"),
            "Intermediate" to GrammarLesson("Địa lý (Trung cấp)",
                "1. So sánh hơn: Vietnam is hotter than Russia.\n" +
                        "2. Mạo từ 'The': The Nile, The Alps, The Pacific.\n" +
                        "3. Câu điều kiện loại 1: If you go north, it gets colder.\n" +
                        "4. Giới từ chỉ vị trí: Located in, Situated on.\n" +
                        "5. Which questions: Which country is larger?"),
            "Advanced" to GrammarLesson("Địa lý (Nâng cao)",
                "1. Câu bị động (Vị trí): Hanoi is situated in the north.\n" +
                        "2. Nguyên nhân/Kết quả: Due to climate change, sea levels rise.\n" +
                        "3. Mệnh đề quan hệ không xác định: Paris, which is in France, is beautiful.\n" +
                        "4. Đảo ngữ với trạng từ chỉ nơi chốn: On the hill stands a castle.\n" +
                        "5. Phân từ hiện tại: Running through the city, the river is clean.")
        ),
        "Chủ đề Kinh doanh" to mapOf(
            "Beginner" to GrammarLesson("Kinh doanh (Cơ bản)",
                "1. Số đếm và Giá tiền: 100 dollars, 50 percent.\n" +
                        "2. Want/Need: I need a pen. I want to buy.\n" +
                        "3. Hiện tại đơn (Công việc): He works in a bank.\n" +
                        "4. Động từ khuyết thiếu (Đề nghị): Can I help you?\n" +
                        "5. Sở hữu: The company's profit."),
            "Intermediate" to GrammarLesson("Kinh doanh (Trung cấp)",
                "1. Hiện tại hoàn thành: Have you finished the report?\n" +
                        "2. Động từ khuyết thiếu (Bắt buộc): Must, Have to, Should.\n" +
                        "3. Tương lai (Kế hoạch): We are meeting the client tomorrow.\n" +
                        "4. So sánh (Lợi nhuận): Profit is higher than last year.\n" +
                        "5. Câu điều kiện loại 1 (Thương lượng): If you buy 10, you get a discount."),
            "Advanced" to GrammarLesson("Kinh doanh (Nâng cao)",
                "1. Ngôn ngữ trang trọng: Therefore, However, Furthermore.\n" +
                        "2. Câu điều kiện hỗn hợp: If we had invested, we would be rich now.\n" +
                        "3. Câu bị động (Báo cáo): The decision was made by the board.\n" +
                        "4. Tương lai hoàn thành: We will have finished by Friday.\n" +
                        "5. Cấu trúc đảo ngữ trong kinh doanh: Should you have any questions, contact us.")
        ),
        "Chủ đề Thiên nhiên" to mapOf(
            "Beginner" to GrammarLesson("Thiên nhiên (Cơ bản)",
                "1. Thời tiết: It is sunny. It is raining.\n" +
                        "2. Các mùa: In summer, In winter.\n" +
                        "3. Tính từ mô tả: Green tree, Blue sky, Hot sun.\n" +
                        "4. Can see: I can see a bird.\n" +
                        "5. Look at: Look at the moon."),
            "Intermediate" to GrammarLesson("Thiên nhiên (Trung cấp)",
                "1. Câu điều kiện loại 1: If it rains, plants grow.\n" +
                        "2. Tương lai đơn (Dự đoán): It will snow tomorrow.\n" +
                        "3. So sánh: Summer is hotter than spring.\n" +
                        "4. Because/So: Because it rained, the grass is wet.\n" +
                        "5. Hiện tại hoàn thành (Thay đổi): The climate has changed."),
            "Advanced" to GrammarLesson("Thiên nhiên (Nâng cao)",
                "1. Câu bị động: Trees are being cut down.\n" +
                        "2. Câu điều kiện loại 2: If we saved water, we would help Earth.\n" +
                        "3. Mệnh đề nguyên nhân: Due to global warming, ice melts.\n" +
                        "4. Unless: Unless we act, nature will die.\n" +
                        "5. Danh từ hóa: The destruction of forests is bad.")
        ),
        "Chủ đề Văn hóa" to mapOf(
            "Beginner" to GrammarLesson("Văn hóa (Cơ bản)",
                "1. Quốc gia/Quốc tịch: I am from Vietnam. I am Vietnamese.\n" +
                        "2. Giới từ thời gian (Lễ hội): At Christmas, On Tet holiday.\n" +
                        "3. Hiện tại đơn (Phong tục): We visit family on Tet.\n" +
                        "4. Trạng từ tần suất: We usually wear Ao Dai.\n" +
                        "5. Like/Don't like: I like traditional music."),
            "Intermediate" to GrammarLesson("Văn hóa (Trung cấp)",
                "1. So sánh bằng: Tet is as important as Christmas.\n" +
                        "2. Động từ khuyết thiếu (Quy tắc): You must take off shoes.\n" +
                        "3. Mệnh đề quan hệ: The festival which I like best is...\n" +
                        "4. Quá khứ đơn (Kể về truyền thống): The legend started long ago.\n" +
                        "5. It is polite to...: It is polite to bow."),
            "Advanced" to GrammarLesson("Văn hóa (Nâng cao)",
                "1. Thể giả định: It is vital that traditions be preserved.\n" +
                        "2. Câu bị động khách quan: It is said that red brings luck.\n" +
                        "3. Thành ngữ văn hóa: When in Rome, do as the Romans do.\n" +
                        "4. Cấu trúc phức: Not only is it fun, but it is meaningful.\n" +
                        "5. Đảo ngữ: Seldom do we see such a ceremony.")
        ),
        "Chủ đề Công việc" to mapOf(
            "Beginner" to GrammarLesson("Công việc (Cơ bản)",
                "1. Giới thiệu nghề: I am a teacher. He is a doctor.\n" +
                        "2. Giới từ nơi chốn: Work in an office, Work at a school.\n" +
                        "3. Hiện tại đơn (Lịch trình): I start at 8 AM.\n" +
                        "4. Câu hỏi 'What': What do you do?\n" +
                        "5. Like + V-ing: I like working here."),
            "Intermediate" to GrammarLesson("Công việc (Trung cấp)",
                "1. Danh động từ/Động từ nguyên mẫu: I enjoy working. I want to quit.\n" +
                        "2. Tương lai dự định: I am going to apply for a job.\n" +
                        "3. Động từ khuyết thiếu: You must finish this.\n" +
                        "4. Hiện tại hoàn thành (Kinh nghiệm): I have been a nurse for 2 years.\n" +
                        "5. Used to: I used to work in sales."),
            "Advanced" to GrammarLesson("Công việc (Nâng cao)",
                "1. Tương lai tiếp diễn: I will be working at 9 AM.\n" +
                        "2. Câu điều kiện loại 3: If I had studied, I would have got the job.\n" +
                        "3. Văn phong trang trọng: Please find attached my CV.\n" +
                        "4. Cấu trúc 'It is high time': It is high time we hired someone.\n" +
                        "5. Câu bị động (Trang trọng): You are required to wear a suit.")
        )
    )
    // A map to hold all questions, structured by Topic -> Level -> Questions
    // CÂU HỎI TRẮC NGHIỆM (15 CHỦ ĐỀ)
    // ============================================================================================
    private val allQuestions = mapOf(
        "Chủ đề Gia đình" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("This ___ my mother.", listOf("is", "are", "am", "be"), "is"),
                GrammarQuestion("I ___ a brother.", listOf("have", "has", "is", "am"), "have"),
                GrammarQuestion("___ is he? - He is my dad.", listOf("Who", "What", "Where", "When"), "Who"),
                GrammarQuestion("This is ___ sister.", listOf("my", "I", "me", "mine"), "my"),
                GrammarQuestion("How old ___ your father?", listOf("is", "are", "does", "do"), "is"),
                GrammarQuestion("She ___ two sons.", listOf("has", "have", "is", "are"), "has"),
                GrammarQuestion("They ___ my parents.", listOf("are", "is", "am", "be"), "are")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("This is my ___ car.", listOf("father's", "father", "fathers", "father is"), "father's"),
                GrammarQuestion("She is ___ than me.", listOf("older", "old", "more old", "oldest"), "older"),
                GrammarQuestion("I was ___ up by my grandmother.", listOf("brought", "grown", "taken", "held"), "brought"),
                GrammarQuestion("You look ___ your mother.", listOf("like", "as", "same", "to"), "like"),
                GrammarQuestion("Do you get ___ with your siblings?", listOf("along", "up", "over", "by"), "along"),
                GrammarQuestion("My brother is the ___ in the family.", listOf("youngest", "younger", "young", "most young"), "youngest"),
                GrammarQuestion("I take ___ my dad.", listOf("after", "on", "in", "for"), "after")
            ),
            "Advanced" to listOf(
                GrammarQuestion("My uncle, ___ lives in USA, is visiting.", listOf("who", "whom", "which", "whose"), "who"),
                GrammarQuestion("It was my mom ___ cooked this meal.", listOf("who", "which", "whom", "whose"), "who"),
                GrammarQuestion("Rarely ___ we argue with each other.", listOf("do", "did", "have", "are"), "do"),
                GrammarQuestion("He is the black ___ of the family.", listOf("sheep", "dog", "cat", "bird"), "sheep"),
                GrammarQuestion("I wish I ___ spent more time with him.", listOf("had", "have", "has", "did"), "had"),
                GrammarQuestion("Family is flesh and ___.", listOf("blood", "bone", "skin", "heart"), "blood"),
                GrammarQuestion("My father, ___ opinion I respect, said no.", listOf("whose", "who", "whom", "that"), "whose")
            )
        ),
        "Chủ đề Động vật" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("I have two ___.", listOf("cats", "cat", "cates", "cat's"), "cats"),
                GrammarQuestion("Birds ___ fly.", listOf("can", "do", "are", "have"), "can"),
                GrammarQuestion("I ___ dogs.", listOf("like", "likes", "liking", "to like"), "like"),
                GrammarQuestion("There ___ a lion in the cage.", listOf("is", "are", "be", "am"), "is"),
                GrammarQuestion("The rabbit is ___.", listOf("fast", "fastly", "fasts", "faster"), "fast"),
                GrammarQuestion("Fish ___ swim.", listOf("can", "do", "are", "have"), "can"),
                GrammarQuestion("Look at the ___.", listOf("fish", "fishes", "fishs", "fish's"), "fish")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("A cheetah is ___ than a horse.", listOf("faster", "fast", "fastest", "more fast"), "faster"),
                GrammarQuestion("Look! The dog ___.", listOf("is running", "runs", "ran", "run"), "is running"),
                GrammarQuestion("If it sees you, it ___ run away.", listOf("will", "would", "did", "does"), "will"),
                GrammarQuestion("A ___ of birds is flying.", listOf("flock", "herd", "group", "pack"), "flock"),
                GrammarQuestion("Monkeys live ___ the jungle.", listOf("in", "on", "at", "to"), "in"),
                GrammarQuestion("This is the ___ animal in the zoo.", listOf("biggest", "big", "bigger", "more big"), "biggest"),
                GrammarQuestion("A ___ of cows.", listOf("herd", "flock", "pack", "school"), "herd")
            ),
            "Advanced" to listOf(
                GrammarQuestion("The mouse ___ by the cat.", listOf("was eaten", "ate", "eaten", "eating"), "was eaten"),
                GrammarQuestion("I saw a ___ lion.", listOf("sleeping", "sleep", "slept", "sleeps"), "sleeping"),
                GrammarQuestion("___ being small, ants are strong.", listOf("Despite", "Although", "Even", "But"), "Despite"),
                GrammarQuestion("Never ___ I seen a real tiger.", listOf("have", "had", "did", "do"), "have"),
                GrammarQuestion("The dinosaur is believed ___ lived long ago.", listOf("to have", "to has", "having", "had"), "to have"),
                GrammarQuestion("___ hunted, the deer ran away.", listOf("Being", "Be", "Been", "To be"), "Being"),
                GrammarQuestion("Not only ___ it bark, it bites.", listOf("does", "do", "is", "was"), "does")
            )
        ),
        "Chủ đề Đồ ăn & Uống" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("I have an ___.", listOf("apple", "banana", "bread", "rice"), "apple"),
                GrammarQuestion("I want ___ water.", listOf("some", "a", "an", "any"), "some"),
                GrammarQuestion("I ___ pizza.", listOf("like", "likes", "liking", "to like"), "like"),
                GrammarQuestion("Do you want ___ banana?", listOf("a", "an", "some", "any"), "a"),
                GrammarQuestion("We ___ rice every day.", listOf("eat", "eats", "eating", "ate"), "eat"),
                GrammarQuestion("She ___ cooking.", listOf("loves", "love", "loving", "to love"), "loves"),
                GrammarQuestion("___ you like milk?", listOf("Do", "Are", "Is", "Have"), "Do")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("I ___ like a menu, please.", listOf("would", "will", "do", "can"), "would"),
                GrammarQuestion("A ___ of water.", listOf("bottle", "slice", "piece", "loaf"), "bottle"),
                GrammarQuestion("This soup is too ___.", listOf("salty", "salt", "salts", "salted"), "salty"),
                GrammarQuestion("___ sugar do you need?", listOf("How much", "How many", "How long", "How often"), "How much"),
                GrammarQuestion("I prefer tea ___ coffee.", listOf("to", "than", "over", "more"), "to"),
                GrammarQuestion("A ___ of bread.", listOf("slice", "bottle", "can", "bar"), "slice"),
                GrammarQuestion("___ eggs do we have?", listOf("How many", "How much", "What", "Which"), "How many")
            ),
            "Advanced" to listOf(
                GrammarQuestion("The onions are ___ finely.", listOf("chopped", "chop", "chopping", "chops"), "chopped"),
                GrammarQuestion("Add a ___ of salt.", listOf("pinch", "punch", "pack", "piece"), "pinch"),
                GrammarQuestion("___ eating, wash your hands.", listOf("Before", "After", "While", "When"), "Before"),
                GrammarQuestion("It ___ like chicken.", listOf("tastes", "taste", "tasting", "tasted"), "tastes"),
                GrammarQuestion("The fresher, the ___.", listOf("better", "good", "best", "gooder"), "better"),
                GrammarQuestion("The cake ___ baked yesterday.", listOf("was", "is", "were", "are"), "was"),
                GrammarQuestion("It smells ___ good.", listOf("so", "such", "too", "enough"), "so")
            )
        ),
        "Chủ đề Du lịch" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("___ is the hotel?", listOf("Where", "What", "When", "Who"), "Where"),
                GrammarQuestion("I am ___ to visit Paris.", listOf("going", "go", "gone", "went"), "going"),
                GrammarQuestion("I go ___ bus.", listOf("by", "on", "in", "with"), "by"),
                GrammarQuestion("I ___ to travel.", listOf("want", "wants", "wanting", "wanted"), "want"),
                GrammarQuestion("What time ___ the train leave?", listOf("does", "do", "is", "are"), "does"),
                GrammarQuestion("We walk ___ foot.", listOf("on", "by", "in", "with"), "on"),
                GrammarQuestion("She is ___ to Hanoi.", listOf("going", "go", "gone", "went"), "going")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("I ___ to Japan twice.", listOf("have been", "was", "am", "go"), "have been"),
                GrammarQuestion("You ___ visit Hoi An.", listOf("should", "would", "did", "do"), "should"),
                GrammarQuestion("I ___ there last year.", listOf("went", "go", "have gone", "gone"), "went"),
                GrammarQuestion("We are ___ the airport.", listOf("at", "on", "in", "to"), "at"),
                GrammarQuestion("It's beautiful, ___ it?", listOf("isn't", "is", "doesn't", "does"), "isn't"),
                GrammarQuestion("Have you ___ seen snow?", listOf("ever", "never", "yet", "just"), "ever"),
                GrammarQuestion("We stayed ___ a hotel.", listOf("in", "on", "to", "for"), "in")
            ),
            "Advanced" to listOf(
                GrammarQuestion("If I had money, I ___ travel.", listOf("would", "will", "can", "may"), "would"),
                GrammarQuestion("I wish I ___ in Bali.", listOf("were", "am", "was", "be"), "were"),
                GrammarQuestion("By 8 PM, I ___ arrived.", listOf("will have", "will has", "have", "had"), "will have"),
                GrammarQuestion("Nowhere ___ as beautiful as here.", listOf("is", "are", "was", "were"), "is"),
                GrammarQuestion("___ on the hill, the hotel is nice.", listOf("Located", "Locating", "Locate", "Locates"), "Located"),
                GrammarQuestion("Had I known, I ___ gone.", listOf("would have", "will have", "would", "will"), "would have"),
                GrammarQuestion("Not only ___ it cheap, but good.", listOf("is", "are", "was", "were"), "is")
            )
        ),
        "Chủ đề Công nghệ" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("I ___ my phone daily.", listOf("use", "uses", "using", "used"), "use"),
                GrammarQuestion("___ you use a computer?", listOf("Can", "Do", "Are", "Is"), "Can"),
                GrammarQuestion("___ here to start.", listOf("Click", "Clicks", "Clicking", "Clicked"), "Click"),
                GrammarQuestion("This is ___ laptop.", listOf("my", "me", "I", "mine"), "my"),
                GrammarQuestion("I am ___ the internet.", listOf("on", "at", "in", "to"), "on"),
                GrammarQuestion("___ enter your password.", listOf("Please", "Do", "Can", "Are"), "Please"),
                GrammarQuestion("My phone ___ new.", listOf("is", "are", "am", "be"), "is")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("Phones are ___ in China.", listOf("made", "make", "making", "makes"), "made"),
                GrammarQuestion("Laptops are ___ than tablets.", listOf("faster", "fast", "fastest", "more fast"), "faster"),
                GrammarQuestion("Click ___ save.", listOf("to", "for", "with", "at"), "to"),
                GrammarQuestion("I enjoy ___.", listOf("coding", "code", "to code", "coded"), "coding"),
                GrammarQuestion("It is used ___ photos.", listOf("to take", "taking", "take", "took"), "to take"),
                GrammarQuestion("This app is ___ useful.", listOf("very", "much", "many", "a lot"), "very"),
                GrammarQuestion("Have you ___ the file?", listOf("saved", "save", "saving", "saves"), "saved")
            ),
            "Advanced" to listOf(
                GrammarQuestion("AI ___ changed life by 2050.", listOf("will have", "will has", "would have", "had"), "will have"),
                GrammarQuestion("___ downloading, do not close.", listOf("While", "During", "For", "Since"), "While"),
                GrammarQuestion("You ___ have saved it.", listOf("could", "can", "will", "may"), "could"),
                GrammarQuestion("The app ___ I use is free.", listOf("that", "who", "whom", "whose"), "that"),
                GrammarQuestion("The more tech advances, the ___ life gets.", listOf("easier", "easy", "easiest", "more easy"), "easier"),
                GrammarQuestion("It is believed ___ technology helps.", listOf("that", "this", "what", "which"), "that"),
                GrammarQuestion("Hardly ___ I use this software.", listOf("do", "did", "have", "am"), "do")
            )
        ),
        "Chủ đề Khoa học" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("Water ___ at 100 degrees.", listOf("boils", "boil", "boiling", "boiled"), "boils"),
                GrammarQuestion("The sun is ___.", listOf("yellow", "circle", "hot", "all of above"), "yellow"),
                GrammarQuestion("Stars are ___ the sky.", listOf("in", "on", "at", "to"), "in"),
                GrammarQuestion("Plants ___ water.", listOf("need", "needs", "needing", "needed"), "need"),
                GrammarQuestion("It is made ___ glass.", listOf("of", "by", "in", "for"), "of"),
                GrammarQuestion("The earth ___ round.", listOf("is", "are", "am", "be"), "is"),
                GrammarQuestion("___ is the moon?", listOf("Where", "What", "When", "Who"), "Where")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("If you heat ice, it ___.", listOf("melts", "melt", "melting", "melted"), "melts"),
                GrammarQuestion("It ___ rain tomorrow.", listOf("might", "must", "should", "can"), "might"),
                GrammarQuestion("Jupiter is the ___ planet.", listOf("biggest", "big", "bigger", "more big"), "biggest"),
                GrammarQuestion("The experiment ___ conducted.", listOf("was", "is", "were", "are"), "was"),
                GrammarQuestion("___ it rained, it is wet.", listOf("Because", "So", "But", "And"), "Because"),
                GrammarQuestion("Light travels ___ than sound.", listOf("faster", "fast", "fastest", "more fast"), "faster"),
                GrammarQuestion("Gravity pulls things ___.", listOf("down", "up", "left", "right"), "down")
            ),
            "Advanced" to listOf(
                GrammarQuestion("Experiments ___ be done carefully.", listOf("must", "can", "will", "shall"), "must"),
                GrammarQuestion("___ to gravity, things fall.", listOf("Due", "Because", "Since", "As"), "Due"),
                GrammarQuestion("The gas ___ is toxic.", listOf("released", "release", "releasing", "releases"), "released"),
                GrammarQuestion("___ that there is life on Mars.", listOf("Suppose", "Supposing", "Supposed", "Suppose to"), "Suppose"),
                GrammarQuestion("Scarcely ___ the reaction started.", listOf("had", "have", "did", "was"), "had"),
                GrammarQuestion("It is known ___ the earth is round.", listOf("that", "this", "which", "what"), "that"),
                GrammarQuestion("Science is ___ important.", listOf("increasingly", "increase", "increasing", "increased"), "increasingly")
            )
        ),
        "Chủ đề Thể thao" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("I ___ football.", listOf("play", "do", "go", "make"), "play"),
                GrammarQuestion("I ___ swim.", listOf("can", "do", "am", "have"), "can"),
                GrammarQuestion("He is ___ the ball.", listOf("kicking", "kick", "kicks", "kicked"), "kicking"),
                GrammarQuestion("I ___ tennis.", listOf("like", "likes", "liking", "to like"), "like"),
                GrammarQuestion("___ play soccer.", listOf("Let's", "Let", "Lets", "Let us"), "Let's"),
                GrammarQuestion("___ you run?", listOf("Do", "Are", "Is", "Have"), "Do"),
                GrammarQuestion("She ___ yoga.", listOf("does", "plays", "goes", "makes"), "does")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("Who ___ the match?", listOf("won", "win", "winning", "wins"), "won"),
                GrammarQuestion("He runs ___.", listOf("quickly", "quick", "quicker", "quickest"), "quickly"),
                GrammarQuestion("He is ___ than me.", listOf("stronger", "strong", "strongest", "more strong"), "stronger"),
                GrammarQuestion("You ___ touch the ball.", listOf("must not", "can not", "may not", "need not"), "must not"),
                GrammarQuestion("We went ___ last week.", listOf("hiking", "hike", "hiked", "to hike"), "hiking"),
                GrammarQuestion("She plays ___ well.", listOf("very", "much", "many", "a lot"), "very"),
                GrammarQuestion("The game ___ exciting.", listOf("was", "is", "were", "are"), "was")
            ),
            "Advanced" to listOf(
                GrammarQuestion("You should ___ up first.", listOf("warm", "hot", "heat", "fire"), "warm"),
                GrammarQuestion("The coach said we ___ train.", listOf("had to", "have to", "must", "should"), "had to"),
                GrammarQuestion("The goal ___ scored by him.", listOf("was", "is", "were", "are"), "was"),
                GrammarQuestion("I ___ be playing tomorrow.", listOf("will", "would", "am", "was"), "will"),
                GrammarQuestion("It ___ years to be a pro.", listOf("takes", "take", "taking", "took"), "takes"),
                GrammarQuestion("He decided to ___ up.", listOf("give", "take", "make", "do"), "give"),
                GrammarQuestion("Having ___ the game, they celebrated.", listOf("won", "win", "winning", "wins"), "won")
            )
        ),
        "Chủ đề Âm nhạc" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("I like ___ to music.", listOf("listening", "listen", "listened", "listens"), "listening"),
                GrammarQuestion("___ music do you like?", listOf("What", "Who", "Where", "When"), "What"),
                GrammarQuestion("I ___ listen to pop.", listOf("always", "every", "all", "day"), "always"),
                GrammarQuestion("___ you play guitar?", listOf("Can", "Do", "Are", "Is"), "Can"),
                GrammarQuestion("My favorite song ___ 'Hello'.", listOf("is", "are", "am", "be"), "is"),
                GrammarQuestion("She ___ beautifully.", listOf("sings", "sing", "singing", "sang"), "sings"),
                GrammarQuestion("I have ___ guitar.", listOf("a", "an", "the", "-"), "a")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("I ___ to play piano.", listOf("used", "use", "using", "uses"), "used"),
                GrammarQuestion("The song ___ I like is this.", listOf("which", "who", "whom", "whose"), "which"),
                GrammarQuestion("I ___ listening when you called.", listOf("was", "am", "were", "is"), "was"),
                GrammarQuestion("This song is ___ than that.", listOf("better", "good", "best", "gooder"), "better"),
                GrammarQuestion("She ___ music.", listOf("makes", "does", "plays", "sings"), "makes"),
                GrammarQuestion("He is interested ___ jazz.", listOf("in", "on", "at", "with"), "in"),
                GrammarQuestion("I heard him ___.", listOf("singing", "sing", "sang", "sung"), "singing")
            ),
            "Advanced" to listOf(
                GrammarQuestion("___ to music, I relaxed.", listOf("Listening", "Listen", "Listened", "Listens"), "Listening"),
                GrammarQuestion("I suggest he ___ more.", listOf("practice", "practices", "practicing", "practiced"), "practice"),
                GrammarQuestion("It was the melody ___ I liked.", listOf("that", "who", "whom", "whose"), "that"),
                GrammarQuestion("A ___ wooden violin.", listOf("beautiful old", "old beautiful", "wooden beautiful", "beautiful wooden"), "beautiful old"),
                GrammarQuestion("Little ___ she know she'd win.", listOf("did", "do", "does", "done"), "did"),
                GrammarQuestion("The song was ___ by her.", listOf("composed", "compose", "composing", "composes"), "composed"),
                GrammarQuestion("Whatever ___ plays, I listen.", listOf("she", "her", "hers", "herself"), "she")
            )
        ),
        "Chủ đề Nghệ thuật" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("It ___ red.", listOf("is", "are", "am", "be"), "is"),
                GrammarQuestion("There ___ a painting.", listOf("is", "are", "be", "am"), "is"),
                GrammarQuestion("It is ___ the wall.", listOf("on", "in", "at", "to"), "on"),
                GrammarQuestion("It is ___.", listOf("beautiful", "beauty", "beautify", "beautifully"), "beautiful"),
                GrammarQuestion("I ___ with a pencil.", listOf("draw", "draws", "drawing", "drew"), "draw"),
                GrammarQuestion("She ___ an artist.", listOf("is", "are", "am", "be"), "is"),
                GrammarQuestion("I like ___ color.", listOf("this", "these", "those", "that's"), "this")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("The tree is ___ the background.", listOf("in", "on", "at", "to"), "in"),
                GrammarQuestion("It ___ real.", listOf("looks", "look", "looking", "looked"), "looks"),
                GrammarQuestion("It was ___ by Picasso.", listOf("painted", "paint", "painting", "paints"), "painted"),
                GrammarQuestion("It is ___ beautiful as a photo.", listOf("as", "so", "like", "than"), "as"),
                GrammarQuestion("I am ___ in art.", listOf("interested", "interesting", "interest", "interests"), "interested"),
                GrammarQuestion("This picture is ___ amazing.", listOf("absolutely", "very", "too", "enough"), "absolutely"),
                GrammarQuestion("It reminds me ___ home.", listOf("of", "about", "for", "with"), "of")
            ),
            "Advanced" to listOf(
                GrammarQuestion("___ is key in art.", listOf("Creativity", "Creative", "Create", "Creating"), "Creativity"),
                GrammarQuestion("It ___ be a masterpiece.", listOf("must", "can", "should", "will"), "must"),
                GrammarQuestion("The composition is ___.", listOf("balanced", "balance", "balancing", "balances"), "balanced"),
                GrammarQuestion("___ a war scene, it is sad.", listOf("Depicting", "Depict", "Depicted", "Depicts"), "Depicting"),
                GrammarQuestion("___ I like is the color.", listOf("What", "That", "Which", "Who"), "What"),
                GrammarQuestion("Art is highly ___.", listOf("subjective", "subject", "subjectively", "subjects"), "subjective"),
                GrammarQuestion("The artist, ___ work is famous...", listOf("whose", "who", "whom", "that"), "whose")
            )
        ),
        "Chủ đề Lịch sử" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("He ___ a king.", listOf("was", "is", "were", "are"), "was"),
                GrammarQuestion("In ___.", listOf("1990", "year 1990", "the 1990", "years"), "1990"),
                GrammarQuestion("He ___ here.", listOf("lived", "live", "living", "lives"), "lived"),
                GrammarQuestion("Ten years ___.", listOf("ago", "before", "past", "then"), "ago"),
                GrammarQuestion("It happened ___ the 19th century.", listOf("in", "on", "at", "to"), "in"),
                GrammarQuestion("They ___ soldiers.", listOf("were", "was", "is", "are"), "were"),
                GrammarQuestion("The war ___ bad.", listOf("was", "is", "were", "are"), "was")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("People ___ fighting when...", listOf("were", "was", "are", "is"), "were"),
                GrammarQuestion("___ he was ruling, war started.", listOf("While", "During", "For", "Since"), "While"),
                GrammarQuestion("People ___ to travel by horse.", listOf("used", "use", "using", "uses"), "used"),
                GrammarQuestion("He ___ to Paris in 1800.", listOf("went", "go", "gone", "goes"), "went"),
                GrammarQuestion("___ the war, life was hard.", listOf("During", "While", "When", "As"), "During"),
                GrammarQuestion("Before the revolution, they ___ poor.", listOf("were", "are", "have been", "had been"), "were"),
                GrammarQuestion("History ___ interesting.", listOf("is", "are", "were", "was"), "is")
            ),
            "Advanced" to listOf(
                GrammarQuestion("The war ___ ended before he was born.", listOf("had", "has", "have", "having"), "had"),
                GrammarQuestion("It is ___ that he was brave.", listOf("said", "say", "saying", "says"), "said"),
                GrammarQuestion("The castle ___ built in 1800.", listOf("was", "is", "were", "are"), "was"),
                GrammarQuestion("No sooner ___ the king died...", listOf("had", "have", "has", "did"), "had"),
                GrammarQuestion("He ___ often visit the poor.", listOf("would", "will", "can", "may"), "would"),
                GrammarQuestion("___ known the history, I understand.", listOf("Having", "Have", "Has", "Had"), "Having"),
                GrammarQuestion("Not until 1945 ___ peace come.", listOf("did", "do", "does", "done"), "did")
            )
        ),
        "Chủ đề Địa lý" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("Go ___.", listOf("North", "Up", "High", "Tall"), "North"),
                GrammarQuestion("The ocean is ___.", listOf("biggest", "big", "bigger", "more big"), "biggest"),
                GrammarQuestion("I live ___ Vietnam.", listOf("in", "on", "at", "to"), "in"),
                GrammarQuestion("There ___ many rivers.", listOf("are", "is", "be", "am"), "are"),
                GrammarQuestion("___ is Hanoi?", listOf("Where", "What", "When", "Who"), "Where"),
                GrammarQuestion("This is a ___.", listOf("map", "mapping", "mapped", "maps"), "map"),
                GrammarQuestion("The mountain is ___.", listOf("high", "tall", "big", "large"), "high")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("Vietnam is ___ than UK.", listOf("hotter", "hot", "hottest", "more hot"), "hotter"),
                GrammarQuestion("___ Nile is a river.", listOf("The", "A", "An", "-"), "The"),
                GrammarQuestion("If you go north, it ___ colder.", listOf("gets", "get", "getting", "got"), "gets"),
                GrammarQuestion("Hanoi is ___ in the north.", listOf("located", "location", "locate", "locates"), "located"),
                GrammarQuestion("___ country is larger?", listOf("Which", "What", "Who", "Where"), "Which"),
                GrammarQuestion("It is situated ___ the coast.", listOf("on", "in", "at", "to"), "on"),
                GrammarQuestion("The population is ___.", listOf("growing", "grow", "grows", "grew"), "growing")
            ),
            "Advanced" to listOf(
                GrammarQuestion("Hanoi is ___ in the north.", listOf("situated", "situation", "situate", "situating"), "situated"),
                GrammarQuestion("___ to climate change, sea rises.", listOf("Due", "Because", "Since", "As"), "Due"),
                GrammarQuestion("Paris, ___ is in France, is nice.", listOf("which", "who", "whom", "that"), "which"),
                GrammarQuestion("On the hill ___ a castle.", listOf("stands", "stand", "standing", "stood"), "stands"),
                GrammarQuestion("Running through the city, the river ___ clean.", listOf("is", "are", "was", "were"), "is"),
                GrammarQuestion("Hardly ___ it rain here.", listOf("does", "do", "did", "is"), "does"),
                GrammarQuestion("It is believed ___ the earth is round.", listOf("that", "this", "which", "what"), "that")
            )
        ),
        "Chủ đề Kinh doanh" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("It costs 100 ___.", listOf("dollars", "dollar", "money", "cash"), "dollars"),
                GrammarQuestion("I ___ a pen.", listOf("need", "needs", "needing", "to need"), "need"),
                GrammarQuestion("He ___ in a bank.", listOf("works", "work", "working", "worked"), "works"),
                GrammarQuestion("___ I help you?", listOf("Can", "Do", "Are", "Is"), "Can"),
                GrammarQuestion("The company's ___.", listOf("profit", "profitable", "profited", "profiting"), "profit"),
                GrammarQuestion("I want to ___.", listOf("buy", "buys", "buying", "bought"), "buy"),
                GrammarQuestion("She is my ___.", listOf("boss", "bos", "boses", "bossing"), "boss")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("Have you ___ the report?", listOf("finished", "finish", "finishing", "finishes"), "finished"),
                GrammarQuestion("You ___ sign here.", listOf("must", "can", "may", "might"), "must"),
                GrammarQuestion("We ___ meeting tomorrow.", listOf("are", "is", "am", "be"), "are"),
                GrammarQuestion("Profit is ___ than last year.", listOf("higher", "high", "highest", "more high"), "higher"),
                GrammarQuestion("If you buy 10, you ___ a discount.", listOf("get", "got", "getting", "gets"), "get"),
                GrammarQuestion("I have ___ working for 2 years.", listOf("been", "be", "being", "was"), "been"),
                GrammarQuestion("Let's ___ a deal.", listOf("make", "do", "create", "have"), "make")
            ),
            "Advanced" to listOf(
                GrammarQuestion("___, we accept the offer.", listOf("Therefore", "Because", "But", "So"), "Therefore"),
                GrammarQuestion("If we ___ invested, we'd be rich.", listOf("had", "have", "has", "did"), "had"),
                GrammarQuestion("The decision was ___ by the board.", listOf("made", "make", "making", "makes"), "made"),
                GrammarQuestion("We will have ___ by Friday.", listOf("finished", "finish", "finishing", "finishes"), "finished"),
                GrammarQuestion("Should you have questions, ___ us.", listOf("contact", "contacts", "contacting", "contacted"), "contact"),
                GrammarQuestion("The company is rumored ___ sold.", listOf("to be", "being", "be", "been"), "to be"),
                GrammarQuestion("___ inflation, prices rose.", listOf("Due to", "Because", "Since", "As"), "Due to")
            )
        ),
        "Chủ đề Thiên nhiên" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("It is ___.", listOf("sunny", "sun", "suns", "suning"), "sunny"),
                GrammarQuestion("___ summer, it is hot.", listOf("In", "On", "At", "To"), "In"),
                GrammarQuestion("The tree is ___.", listOf("green", "greener", "greenly", "greens"), "green"),
                GrammarQuestion("I can ___ a bird.", listOf("see", "saw", "seen", "seeing"), "see"),
                GrammarQuestion("Look ___ the moon.", listOf("at", "on", "in", "to"), "at"),
                GrammarQuestion("It is ___ raining.", listOf("is", "are", "am", "be"), "is"),
                GrammarQuestion("The sky is ___.", listOf("blue", "blues", "bluely", "blueing"), "blue")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("If it rains, plants ___.", listOf("grow", "grows", "growing", "grew"), "grow"),
                GrammarQuestion("It ___ snow tomorrow.", listOf("will", "would", "did", "does"), "will"),
                GrammarQuestion("Summer is ___ than winter.", listOf("hotter", "hot", "hottest", "more hot"), "hotter"),
                GrammarQuestion("___ it rained, it is wet.", listOf("Because", "So", "But", "And"), "Because"),
                GrammarQuestion("The climate ___ changed.", listOf("has", "have", "had", "did"), "has"),
                GrammarQuestion("The wind is ___.", listOf("blowing", "blow", "blew", "blown"), "blowing"),
                GrammarQuestion("We must ___ nature.", listOf("protect", "protects", "protecting", "protected"), "protect")
            ),
            "Advanced" to listOf(
                GrammarQuestion("Trees are ___ cut down.", listOf("being", "be", "been", "to be"), "being"),
                GrammarQuestion("If we saved water, we ___ help Earth.", listOf("would", "will", "can", "may"), "would"),
                GrammarQuestion("Due ___ global warming, ice melts.", listOf("to", "of", "for", "in"), "to"),
                GrammarQuestion("___ we act, nature will die.", listOf("Unless", "If", "When", "As"), "Unless"),
                GrammarQuestion("The ___ of forests is bad.", listOf("destruction", "destroy", "destroying", "destroys"), "destruction"),
                GrammarQuestion("It is believed ___ climate is changing.", listOf("that", "this", "which", "what"), "that"),
                GrammarQuestion("Nature needs ___.", listOf("preserving", "preserve", "preserved", "preserves"), "preserving")
            )
        ),
        "Chủ đề Văn hóa" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("I am ___ Vietnam.", listOf("from", "of", "in", "at"), "from"),
                GrammarQuestion("___ Tet, we visit family.", listOf("At", "On", "In", "To"), "At"),
                GrammarQuestion("We ___ nice clothes.", listOf("wear", "wears", "wearing", "wore"), "wear"),
                GrammarQuestion("I ___ usually happy.", listOf("am", "is", "are", "be"), "am"),
                GrammarQuestion("I ___ traditional music.", listOf("like", "likes", "liking", "to like"), "like"),
                GrammarQuestion("She is ___ American.", listOf("an", "a", "the", "-"), "an"),
                GrammarQuestion("People ___ friendly.", listOf("are", "is", "am", "be"), "are")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("Tet is as important ___ Christmas.", listOf("as", "than", "so", "like"), "as"),
                GrammarQuestion("You ___ bow.", listOf("must", "can", "may", "might"), "must"),
                GrammarQuestion("The festival ___ I like best.", listOf("which", "who", "whom", "whose"), "which"),
                GrammarQuestion("The legend ___ long ago.", listOf("started", "start", "starting", "starts"), "started"),
                GrammarQuestion("It is polite ___ bow.", listOf("to", "for", "with", "in"), "to"),
                GrammarQuestion("We ___ visit family.", listOf("usually", "usual", "use", "using"), "usually"),
                GrammarQuestion("It is a ___ tradition.", listOf("long", "length", "longly", "lengthen"), "long")
            ),
            "Advanced" to listOf(
                GrammarQuestion("It is vital that traditions ___ preserved.", listOf("be", "is", "are", "was"), "be"),
                GrammarQuestion("It is ___ that red brings luck.", listOf("said", "say", "saying", "says"), "said"),
                GrammarQuestion("When in Rome, ___ as Romans do.", listOf("do", "did", "done", "doing"), "do"),
                GrammarQuestion("Not only ___ it fun, it is meaningful.", listOf("is", "are", "was", "were"), "is"),
                GrammarQuestion("Seldom ___ we see such a ceremony.", listOf("do", "did", "have", "are"), "do"),
                GrammarQuestion("___ in culture, he knows much.", listOf("Rich", "Riches", "Richly", "Enrich"), "Rich"),
                GrammarQuestion("Whatever ___, we celebrate.", listOf("happens", "happen", "happening", "happened"), "happens")
            )
        ),
        "Chủ đề Công việc" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("I am ___ teacher.", listOf("a", "an", "the", "-"), "a"),
                GrammarQuestion("I work ___ an office.", listOf("in", "on", "at", "to"), "in"),
                GrammarQuestion("I ___ at 8 AM.", listOf("start", "starts", "starting", "started"), "start"),
                GrammarQuestion("___ do you do?", listOf("What", "Where", "When", "Who"), "What"),
                GrammarQuestion("I like ___ here.", listOf("working", "work", "worked", "works"), "working"),
                GrammarQuestion("He ___ a doctor.", listOf("is", "are", "am", "be"), "is"),
                GrammarQuestion("They ___ engineers.", listOf("are", "is", "am", "be"), "are")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("I enjoy ___.", listOf("working", "work", "worked", "works"), "working"),
                GrammarQuestion("I am ___ to apply.", listOf("going", "go", "gone", "went"), "going"),
                GrammarQuestion("You ___ finish this.", listOf("must", "can", "may", "might"), "must"),
                GrammarQuestion("I have ___ a nurse for 2 years.", listOf("been", "be", "being", "was"), "been"),
                GrammarQuestion("I used ___ in sales.", listOf("to work", "working", "work", "worked"), "to work"),
                GrammarQuestion("She is ___ new manager.", listOf("the", "a", "an", "-"), "the"),
                GrammarQuestion("I plan ___ my job.", listOf("to quit", "quitting", "quit", "quitted"), "to quit")
            ),
            "Advanced" to listOf(
                GrammarQuestion("I will ___ working at 9 AM.", listOf("be", "have", "do", "go"), "be"),
                GrammarQuestion("If I had studied, I ___ got the job.", listOf("would have", "will have", "would has", "will has"), "would have"),
                GrammarQuestion("Please find ___ my CV.", listOf("attached", "attach", "attaching", "attachment"), "attached"),
                GrammarQuestion("It is high time we ___ someone.", listOf("hired", "hire", "hiring", "hires"), "hired"),
                GrammarQuestion("You are ___ to wear a suit.", listOf("required", "require", "requiring", "requires"), "required"),
                GrammarQuestion("He is ___ qualified.", listOf("highly", "high", "height", "higher"), "highly"),
                GrammarQuestion("Had I known, I ___ applied.", listOf("would have", "will have", "would has", "will has"), "would have")
            )
        ),
        "Chủ đề Sức khỏe" to mapOf(
            "Beginner" to listOf(
                GrammarQuestion("This is my ___.", listOf("head", "heads", "head's", "heading"), "head"),
                GrammarQuestion("I feel ___.", listOf("sick", "sickness", "sicking", "sicked"), "sick"),
                GrammarQuestion("I ___ a cold.", listOf("have", "has", "had", "having"), "have"),
                GrammarQuestion("___ well.", listOf("Sleep", "Sleeps", "Sleeping", "Slept"), "Sleep"),
                GrammarQuestion("My head ___.", listOf("hurts", "hurt", "hurting", "hurted"), "hurts"),
                GrammarQuestion("I have ___ headache.", listOf("a", "an", "the", "-"), "a"),
                GrammarQuestion("Eat ___ food.", listOf("good", "well", "goodly", "goods"), "good")
            ),
            "Intermediate" to listOf(
                GrammarQuestion("You ___ see a doctor.", listOf("should", "would", "did", "do"), "should"),
                GrammarQuestion("If you hurt, ___ a pill.", listOf("take", "taking", "took", "taken"), "take"),
                GrammarQuestion("I ___ my leg.", listOf("broke", "break", "breaking", "broken"), "broke"),
                GrammarQuestion("How ___ do you exercise?", listOf("often", "long", "much", "many"), "often"),
                GrammarQuestion("I feel ___ better.", listOf("much", "many", "more", "most"), "much"),
                GrammarQuestion("You ___ smoke.", listOf("shouldn't", "should", "do", "don't"), "shouldn't"),
                GrammarQuestion("___ plenty of water.", listOf("Drink", "Drank", "Drunk", "Drinking"), "Drink")
            ),
            "Advanced" to listOf(
                GrammarQuestion("He was ___ to the hospital.", listOf("admitted", "admit", "admitting", "admits"), "admitted"),
                GrammarQuestion("You ___ have gone to the doctor.", listOf("should", "would", "could", "must"), "should"),
                GrammarQuestion("The patient ___ treated.", listOf("was", "is", "were", "are"), "was"),
                GrammarQuestion("The doctor said I ___ rest.", listOf("needed", "need", "needing", "needs"), "needed"),
                GrammarQuestion("___ smoke, it is bad.", listOf("Don't", "Not", "No", "None"), "Don't"),
                GrammarQuestion("It is vital that he ___ medicine.", listOf("take", "takes", "took", "taking"), "take"),
                GrammarQuestion("___ diagnosed early, it's curable.", listOf("If", "Unless", "When", "While"), "If")
            )
        )
    )

    private fun getGenericLesson(topic: String, level: String) = GrammarLesson("Ngữ pháp $topic ($level)", "Nội dung đang được cập nhật...")

    private fun getGenericQuestions(level: String): List<GrammarQuestion> {
        return when (level) {
            "Intermediate" -> listOf(GrammarQuestion("She didn't ___ yesterday.", listOf("see", "saw", "seen", "seeing"), "see"))
            "Advanced" -> listOf(GrammarQuestion("If I had known, I ___ have helped.", listOf("would", "will", "can", "should"), "would"))
            else -> listOf(GrammarQuestion("He ___ a doctor.", listOf("is", "are", "am", "be"), "is")) // Beginner
        }
    }

    private fun getLevelString(level: String): String {
        return when {
            level.lowercase(Locale.ROOT).contains("nâng cao") -> "Advanced"
            level.lowercase(Locale.ROOT).contains("trung bình") -> "Intermediate"
            else -> "Beginner"
        }
    }

    fun getGrammarLesson(topic: String, level: String): GrammarLesson {
        val levelStr = getLevelString(level)
        return allLessons[topic]?.get(levelStr) ?: getGenericLesson(topic.replace("Chủ đề ", ""), levelStr)
    }

    fun getGrammarQuestions(topic: String, level: String): List<GrammarQuestion> {
        val levelStr = getLevelString(level)
        val specific = allQuestions[topic]?.get(levelStr)
        if (specific != null) return specific
        return getGenericQuestions(levelStr)
    }
}
