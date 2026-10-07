class Circle extends Shape {
    double radius;

    Circle(double radius, String color) {
        super(color);
        this.radius = radius;
    }

    double getRadius() {
        return radius;
    }

    void setRadius(double radius) {
        this.radius = radius;
        return;
    }

    double calculateArea() {
        return 22.0 / 7.0 * (radius * radius) ;
    }

    @Override
    void printInfo() {
        System.out.println("The " + color + " Circle, area = " + calculateArea());
        return;
    }
}