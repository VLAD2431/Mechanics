package VLADMIX90.mechanics.listener;

final class WrenchTranslations {
    private WrenchTranslations() {}

    static String property(String property) {
        return switch (property) {
            case "facing" -> "Направление";
            case "rotation" -> "Поворот";
            case "axis" -> "Ось";
            case "half" -> "Половина";
            case "shape" -> "Форма";
            case "type" -> "Тип";
            case "hinge" -> "Петля";
            case "face" -> "Поверхность крепления";
            case "attachment" -> "Крепление";
            case "open" -> "Открыт";
            case "signal_fire" -> "Сигнальный огонь";
            case "north" -> "Северная сторона";
            case "east" -> "Восточная сторона";
            case "south" -> "Южная сторона";
            case "west" -> "Западная сторона";
            case "up" -> "Сверху";
            case "persistent" -> "Не исчезает";
            case "hanging" -> "Подвешен";
            case "eye" -> "Око";
            case "has_book" -> "Есть книга";
            case "has_bottle_0" -> "Бутылочка 1";
            case "has_bottle_1" -> "Бутылочка 2";
            case "has_bottle_2" -> "Бутылочка 3";
            default -> property;
        };
    }

    static String value(String value) {
        return switch (value) {
            case "true" -> "да";
            case "false" -> "нет";
            case "north" -> "север";
            case "north_north_east" -> "северо-северо-восток";
            case "north_east" -> "северо-восток";
            case "east_north_east" -> "востоко-северо-восток";
            case "east" -> "восток";
            case "east_south_east" -> "востоко-юго-восток";
            case "south_east" -> "юго-восток";
            case "south_south_east" -> "юго-юго-восток";
            case "south" -> "юг";
            case "south_south_west" -> "юго-юго-запад";
            case "south_west" -> "юго-запад";
            case "west_south_west" -> "западо-юго-запад";
            case "west" -> "запад";
            case "west_north_west" -> "западо-северо-запад";
            case "north_west" -> "северо-запад";
            case "north_north_west" -> "северо-северо-запад";
            case "up" -> "вверх";
            case "down" -> "вниз";
            case "top" -> "верхняя";
            case "bottom" -> "нижняя";
            case "double" -> "двойной";
            case "straight" -> "прямая";
            case "inner_left" -> "внутренний левый угол";
            case "inner_right" -> "внутренний правый угол";
            case "outer_left" -> "внешний левый угол";
            case "outer_right" -> "внешний правый угол";
            case "left" -> "слева";
            case "right" -> "справа";
            case "floor" -> "пол";
            case "wall" -> "стена";
            case "ceiling" -> "потолок";
            case "single_wall" -> "одна стена";
            case "double_wall" -> "две стены";
            case "none" -> "нет";
            case "low" -> "низкий";
            case "tall" -> "высокий";
            default -> value;
        };
    }
}
