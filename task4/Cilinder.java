class Cilinder extends Circle {
    double height;

    Cilinder(double height, double radius, String color) {
        super(radius, color);
        this.height = height;
    }

    double getHeight() {
        return height;
    }

    void setHeight(double height) {
        this.height = height;
        return;
    }

    double calculateVolume() {
        return calculateArea() * height;
    }

    @Override
    void printInfo() {
        System.out.println("The " + color + " Cilinder, volume = " + calculateVolume());
        return;
    }
}