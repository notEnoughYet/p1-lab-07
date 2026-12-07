import java.util.*;

// Клас Студент, що реалізує Comparable для природного сортування (за середнім балом та прізвищем)
class Student implements Comparable<Student> {
    private String firstName;
    private String lastName;
    private String recordBookNumber;
    private double averageScore;

    public Student(String firstName, String lastName, String recordBookNumber, double averageScore) {
        if (averageScore < 0 || averageScore > 100) {
            throw new IllegalArgumentException("Середній бал має бути в діапазоні від 0 до 100");
        }
        this.firstName = firstName;
        this.lastName = lastName;
        this.recordBookNumber = recordBookNumber;
        this.averageScore = averageScore;
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getRecordBookNumber() { return recordBookNumber; }
    public double getAverageScore() { return averageScore; }

    @Override
    public int compareTo(Student other) {
        // Природний порядок: за спаданням середнього бала, при рівності — за прізвищем
        int res = Double.compare(other.averageScore, this.averageScore);
        if (res == 0) {
            return this.lastName.compareTo(other.lastName);
        }
        return res;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (Заліковка: " + recordBookNumber + ", Бал: " + averageScore + ")";
    }
}

// Клас Факультет, що містить TreeSet студентів та реалізує Comparable для сортування факультетів за назвою
class Faculty implements Comparable<Faculty> {
    private String name;
    private Set<Student> students;

    public Faculty(String name, Comparator<Student> studentComparator) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Назва факультету не може бути порожньою");
        }
        this.name = name;
        // Використовуємо TreeSet з переданим кастомним Comparator для студентів
        this.students = new TreeSet<>(studentComparator);
    }

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Студент не може бути null");
        }
        this.students.add(student);
    }

    public String getName() { return name; }
    public Set<Student> getStudents() { return students; }
    public int getStudentCount() { return students.size(); }

    @Override
    public int compareTo(Faculty other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public String toString() {
        return "Факультет: " + name + " (Студентів: " + students.size() + ")";
    }
}

// Клас Інститут, що містить TreeSet факультетів
class Institute {
    private String name;
    private Set<Faculty> faculties;

    public Institute(String name) {
        this.name = name;
        // TreeSet для факультетів використовує природне сортування (Comparable у Faculty)
        this.faculties = new TreeSet<>();
    }

    public void addFaculty(Faculty faculty) {
        if (faculty == null) {
            throw new IllegalArgumentException("Факультет не може бути null");
        }
        this.faculties.add(faculty);
    }

    // 1. Загальна кількість студентів (використання нетипізованого ітератора Iterator)
    public int getTotalStudentsCount() {
        int total = 0;
        Iterator facultyIterator = faculties.iterator();
        while (facultyIterator.hasNext()) {
            Faculty faculty = (Faculty) facultyIterator.next();
            Iterator studentIterator = faculty.getStudents().iterator();
            while (studentIterator.hasNext()) {
                studentIterator.next();
                total++;
            }
        }
        return total;
    }

    // 2. Факультет з найбільшою кількістю студентів (використання типізованого ітератора Iterator<Faculty>)
    public Faculty getFacultyWithMaxStudents() {
        if (faculties.isEmpty()) return null;

        Faculty maxFaculty = null;
        int maxCount = -1;

        Iterator<Faculty> iterator = faculties.iterator();
        while (iterator.hasNext()) {
            Faculty faculty = iterator.next();
            if (faculty.getStudentCount() > maxCount) {
                maxCount = faculty.getStudentCount();
                maxFaculty = faculty;
            }
        }
        return maxFaculty;
    }

    // 3. Список студентів з середнім балом 95..100 (використання типізованого циклу for-each)
    public List<Student> getTopStudents() {
        List<Student> topStudents = new ArrayList<>();
        for (Faculty faculty : faculties) {
            for (Student student : faculty.getStudents()) {
                if (student.getAverageScore() >= 95.0 && student.getAverageScore() <= 100.0) {
                    topStudents.add(student);
                }
            }
        }
        return topStudents;
    }
}

// Головний клас для запуску
public class Task {
    public static void main(String[] args) {
        // Використовуємо Comparator для сортування студентів за прізвищем та ім'ям
        Comparator<Student> studentByNameComparator = Comparator.comparing(Student::getLastName)
                .thenComparing(Student::getFirstName);

        Institute institute = new Institute("КІТ (Комп'ютерних інформаційних технологій)");

        Faculty fct = new Faculty("ФІОТ", studentByNameComparator);
        fct.addStudent(new Student("Олександр", "Петренко", "KB6101", 92.5));
        fct.addStudent(new Student("Марія", "Коваленко", "KB6102", 98.0));
        fct.addStudent(new Student("Іван", "Шевченко", "KB6103", 95.5));

        Faculty fpm = new Faculty("ФПМ", studentByNameComparator);
        fpm.addStudent(new Student("Анна", "Мельник", "PM6101", 88.0));
        fpm.addStudent(new Student("Максим", "Бойко", "PM6102", 99.1));

        institute.addFaculty(fct);
        institute.addFaculty(fpm);

        System.out.println("1. Загальна кількість студентів в інституті: " + institute.getTotalStudentsCount());

        Faculty maxFac = institute.getFacultyWithMaxStudents();
        System.out.println("2. Факультет з найбільшою кількістю студентів: " +
                (maxFac != null ? maxFac.getName() + " (" + maxFac.getStudentCount() + " студентів)" : "немає"));

        System.out.println("3. Студенти з середнім балом 95..100:");
        List<Student> topStudents = institute.getTopStudents();
        for (Student s : topStudents) {
            System.out.println("   - " + s);
        }
    }
}