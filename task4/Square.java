class Square extends Shape {
    double side;

    Square(double side, String color) {
        super(color);
        this.side = side;
    }

    double getSide() {
        return side;
    }

    void setSide(double side) {
        this.side = side;
        return;
    }

    double calculateArea() {
        return side * side;
    }

    @Override
    void printInfo() {
        System.out.println("The " + color + " Square, area = " + calculateArea());
        return;
    }
}