class Driver {
    public static void main(String args[]) {
        Shape shape = new Shape("red");
        shape.printInfo();

        Square square = new Square(5, "blue");
        square.printInfo();

        Circle circle = new Circle(7, "green");
        circle.printInfo();

        Circle cilinder = new Cilinder(10, 7, "yellow");
        cilinder.printInfo();
    }
}