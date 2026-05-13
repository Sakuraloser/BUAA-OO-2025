public class Main {

    public static void main(String[] args) {
        Library library = new Library();
        Scheduler scheduler = new Scheduler(library);
        scheduler.run();
    }
}
