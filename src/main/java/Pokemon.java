public record Pokemon(int id, String name, String type1, String type2) {
    @Override
    public String toString() {
        if (type2 != null && !type2.isBlank()) {
            return "#" + id + " - " + name + " [" + type1 + ", " + type2 + "]";
        }
        return "#" + id + " - " + name + " [" + type1 + "]";
    }
}