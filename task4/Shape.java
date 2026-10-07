class Shape {
    String color;

    Shape(String color) {
        this.color = color;
    }

    String getColor() {
        return color;
    }

    void setColor(String color) {
        this.color = color;
        return;
    }

    void printInfo() {
        System.out.println("The " + color + " shape");
        return;
    }
}