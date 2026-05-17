package com.example.myapplication

import java.util.Locale

object SentenceData {

    private val familyBeginner = listOf(
        SentenceItem("This is my father.", "Đây là bố của tôi."),
        SentenceItem("She is my mother.", "Bà ấy là mẹ của tôi."),
        SentenceItem("I have a brother.", "Tôi có một người anh trai."),
        SentenceItem("My sister is kind.", "Chị/em gái tôi rất tốt bụng."),
        SentenceItem("We are a happy family.", "Chúng tôi là một gia đình hạnh phúc.")
    )

    private val familyIntermediate = listOf(
        SentenceItem("My grandparents are very old.", "Ông bà của tôi đã rất già."),
        SentenceItem("My aunt lives in the city.", "Dì của tôi sống ở thành phố."),
        SentenceItem("My uncle often tells jokes.", "Chú/cậu của tôi thường kể chuyện cười."),
        SentenceItem("My cousins are coming to visit.", "Các anh chị em họ của tôi sắp đến thăm."),
        SentenceItem("Parents always love their children.", "Cha mẹ luôn yêu thương con cái của họ.")
    )

    private val familyAdvanced = listOf(
        SentenceItem("Family gatherings are always chaotic but fun.", "Những buổi họp mặt gia đình luôn lộn xộn nhưng vui."),
        SentenceItem("He is a distant relative.", "Anh ấy là một người họ hàng xa."),
        SentenceItem("The concept of kinship varies across cultures.", "Khái niệm về quan hệ họ hàng khác nhau giữa các nền văn hóa."),
        SentenceItem("Understanding one's lineage is important for identity.", "Hiểu về dòng dõi rất quan trọng đối với bản sắc."),
        SentenceItem("She values her maternal ties more.", "Cô ấy coi trọng mối quan hệ bên mẹ hơn.")
    )

    // --- Chủ đề Động vật ---
    private val animalBeginner = listOf(
        SentenceItem("The cat is sleeping.", "Con mèo đang ngủ."),
        SentenceItem("I have a pet dog.", "Tôi có một con chó cưng."),
        SentenceItem("Birds can fly.", "Chim có thể bay."),
        SentenceItem("Fish live in water.", "Cá sống dưới nước."),
        SentenceItem("Horses run fast.", "Ngựa chạy nhanh.")
    )

    private val animalIntermediate = listOf(
        SentenceItem("Elephants have long trunks.", "Voi có vòi dài."),
        SentenceItem("Giraffes have long necks.", "Hươu cao cổ có cổ dài."),
        SentenceItem("Zebras have black and white stripes.", "Ngựa vằn có sọc đen và trắng."),
        SentenceItem("Kangaroos live in Australia.", "Chuột túi sống ở Úc."),
        SentenceItem("Pandas eat bamboo.", "Gấu trúc ăn tre.")
    )

    private val animalAdvanced = listOf(
        SentenceItem("Mammals give birth to live young.", "Động vật có vú sinh con."),
        SentenceItem("Reptiles are cold-blooded animals.", "Bò sát là động vật máu lạnh."),
        SentenceItem("Amphibians can live both on land and in water.", "Động vật lưỡng cư có thể sống cả trên cạn và dưới nước."),
        SentenceItem("Many insects play a vital role in pollination.", "Nhiều côn trùng đóng vai trò quan trọng trong quá trình thụ phấn."),
        SentenceItem("Conservation efforts are crucial for endangered species.", "Nỗ lực bảo tồn là rất quan trọng đối với các loài có nguy cơ tuyệt chủng.")
    )

    // --- Chủ đề Thiên nhiên ---
    private val natureBeginner = listOf(
        SentenceItem("The sun is bright.", "Mặt trời sáng chói."),
        SentenceItem("The moon shines at night.", "Mặt trăng chiếu sáng vào ban đêm."),
        SentenceItem("Look at the stars.", "Hãy nhìn những ngôi sao."),
        SentenceItem("The sky is blue.", "Bầu trời xanh."),
        SentenceItem("It is raining today.", "Hôm nay trời mưa.")
    )

    private val natureIntermediate = listOf(
        SentenceItem("The forest is dense and green.", "Khu rừng rậm rạp và xanh tươi."),
        SentenceItem("The ocean is vast and deep.", "Đại dương rộng lớn và sâu thẳm."),
        SentenceItem("Deserts are very dry.", "Sa mạc rất khô hạn."),
        SentenceItem("We saw a beautiful waterfall.", "Chúng tôi đã thấy một thác nước đẹp."),
        SentenceItem("Rainbows appear after rain.", "Cầu vồng xuất hiện sau cơn mưa.")
    )

    private val natureAdvanced = listOf(
        SentenceItem("Ecosystems are interconnected systems.", "Hệ sinh thái là các hệ thống liên kết với nhau."),
        SentenceItem("Biodiversity is essential for a healthy planet.", "Đa dạng sinh học rất cần thiết cho một hành tinh khỏe mạnh."),
        SentenceItem("Climate change is a global issue.", "Biến đổi khí hậu là một vấn đề toàn cầu."),
        SentenceItem("Pollution harms the environment.", "Ô nhiễm gây hại cho môi trường."),
        SentenceItem("Sustainability aims for long-term well-being.", "Tính bền vững hướng tới sự thịnh vượng lâu dài.")
    )

    // --- Chủ đề Văn hóa ---
    private val cultureBeginner = listOf(
        SentenceItem("Culture is important.", "Văn hóa rất quan trọng."),
        SentenceItem("Traditions are passed down.", "Các truyền thống được lưu truyền."),
        SentenceItem("We celebrate festivals.", "Chúng tôi tổ chức lễ hội."),
        SentenceItem("Music is a universal language.", "Âm nhạc là một ngôn ngữ phổ quát."),
        SentenceItem("Art tells a story.", "Nghệ thuật kể một câu chuyện.")
    )

    private val cultureIntermediate = listOf(
        SentenceItem("Customs vary from country to country.", "Phong tục tập quán khác nhau giữa các quốc gia."),
        SentenceItem("Beliefs shape our worldview.", "Tín ngưỡng định hình thế giới quan của chúng ta."),
        SentenceItem("Values guide our actions.", "Giá trị hướng dẫn hành động của chúng ta."),
        SentenceItem("The city has rich cultural heritage.", "Thành phố có di sản văn hóa phong phú."),
        SentenceItem("Globalization has influenced many cultures.", "Toàn cầu hóa đã ảnh hưởng đến nhiều nền văn hóa.")
    )

    private val cultureAdvanced = listOf(
        SentenceItem("Anthropology studies human societies.", "Nhân chủng học nghiên cứu các xã hội loài người."),
        SentenceItem("Sociology examines social behavior.", "Xã hội học nghiên cứu hành vi xã hội."),
        SentenceItem("Ethnicity is a sense of belonging.", "Dân tộc là một cảm giác thuộc về."),
        SentenceItem("Acculturation is the process of cultural change.", "Tiếp biến văn hóa là quá trình thay đổi văn hóa."),
        SentenceItem("Multiculturalism promotes diversity.", "Đa văn hóa thúc đẩy sự đa dạng.")
    )

    fun getSentences(topic: String, level: String): List<SentenceItem> {
        val normalizedLevel = level.toLowerCase(Locale.ROOT)
        return when (topic) {
            "Chủ đề Gia đình" -> {
                when (normalizedLevel) {
                    "mới bắt đầu" -> familyBeginner
                    "trung bình" -> familyIntermediate
                    "nâng cao" -> familyAdvanced
                    else -> emptyList()
                }
            }
            "Chủ đề Động vật" -> {
                when (normalizedLevel) {
                    "mới bắt đầu" -> animalBeginner
                    "trung bình" -> animalIntermediate
                    "nâng cao" -> animalAdvanced
                    else -> emptyList()
                }
            }
            "Chủ đề Thiên nhiên" -> {
                when (normalizedLevel) {
                    "mới bắt đầu" -> natureBeginner
                    "trung bình" -> natureIntermediate
                    "nâng cao" -> natureAdvanced
                    else -> emptyList()
                }
            }
            "Chủ đề Văn hóa" -> {
                when (normalizedLevel) {
                    "mới bắt đầu" -> cultureBeginner
                    "trung bình" -> cultureIntermediate
                    "nâng cao" -> cultureAdvanced
                    else -> emptyList()
                }
            }
            // TODO: Add other topics and their sentence lists here
            else -> emptyList()
        }
    }
}