import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class QuizService{
    private static final String FILE_NAME = "questions.dat";
    private static final String ADMIN_PASSWORD = "admin123";

    private List<Question> questions;
    private Scanner sc;
     
    public QuizService(){
        sc = new Scanner(System.in);
        questions = loadQuestions();
        if(questions.isEmpty()){
            addSampleQuestions();
            saveQuestions();

        }
    }
    public void start(){
        while(true){
            System.out.println("=====================ONLINE QUIZ AND ASSESSMENT SYSTEM=====================");
            System.out.println("1 Admin login");
            System.out.println("2. Take Quiz") ;
            System.out.println("3. View all questions");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            
            int choice = readInt();
            switch(choice){
                case 1:
                    adminMenu();
                    break;
                case 2:
                    startQuiz();
                    break;
                case 3:
                    viewAllQuestions();
                    break;
                case 4:
                    System.out.println("Thank you for using the Online Quiz and Assessment System. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    private void adminMenu(){
        System.out.print("Enter admin password: ");
        String password = sc.nextLine();
        if(!password.equals(ADMIN_PASSWORD)){
            System.out.println("Invalid admin password.");
            return;
        }
        System.out.println("Admin login successful.");

        while(true){
            System.out.println("1. Add question");
            System.out.println("2. Remove question");
            System.out.println("3. View all questions");
            System.out.println("4. Logout");
            System.out.print("Enter your choice: ");

            int choice = readInt();
            switch(choice){
                case 1:
                    addQuestion();
                    break;
                case 2:
                    deleteQuestion();
                    break;
                case 3:
                    viewAllQuestions();
                    break;
                case 4:
                    System.out.println("Admin logged out.");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    private void addQuestion(){
        System.out.println("Enter question: ");
        String question = sc.nextLine();
        System.out.println("Enter option A: ");
        String optionA = sc.nextLine();
        System.out.println("Enter option B: ");
        String optionB = sc.nextLine();
        System.out.println("Enter option C: ");
        String optionC = sc.nextLine();
        System.out.println("Enter option D: ");
        String optionD = sc.nextLine();

        char correct_answer;
        while(true){
            System.out.println("Enter correct answer (A/B/C/D): ");
            String ans = sc.nextLine().toUpperCase();
            if(ans.length() == 1 && "ABCD".indexOf(ans.charAt(0)) != -1){
                correct_answer = ans.charAt(0);
                break;
            }
            System.out.println("Invalid input. Please enter A, B, C, or D.");
        }
        System.out.println("Enter category: ");
        String category = sc.nextLine();

        System.out.println("Enter difficulty level (Easy/Medium/Hard): ");
        String difficulty_level = sc.nextLine();

        Question newQuestion = new Question(question, optionA, optionB, optionC, optionD, correct_answer, category, difficulty_level);
        questions.add(newQuestion);

        saveQuestions();
        System.out.println("Question added successfully.");
    }
    private void deleteQuestion(){
        if(questions.isEmpty()){
            System.out.println("No questions available to delete.");
            return; 
        }
        viewAllQuestions();
        System.out.print("Enter the question number to delete: ");
        int index = readInt();
        if(index < 1 || index > questions.size()){
            System.out.println("Invalid question number.");
            return;
        }
         
        Question removed = questions.remove(index-1);
        saveQuestions();
        System.out.println("Question deleted successfully: " + removed.getQuestion());

    }
    private void viewAllQuestions(){
        if (questions.isEmpty()){
            System.out.println("No questions available.");
            return;
        }
        System.out.println("All Questions:");
        for(int i=0; i<questions.size();i++){
            questions.get(i).displayQuestion(i+1);
            System.out.println("Correct Answer: " + questions.get(i).getCorrectAnswer());
            System.out.println("--------------------------------------------------");  

        }
    }
    private void startQuiz(){
        if(questions.isEmpty()){
            System.out.println("No questions available. Please contact the administrator.");
            return;
        }
        System.out.print("Enter your name: ");
        String userName = sc.nextLine();    
        if(userName.isEmpty()){
            userName = "Guest";
        }
        System.out.println("Ennter number of questions you want to attempt ");
        int numQuestions = readInt();
        if(numQuestions < 1 || numQuestions > questions.size()){
            System.out.println("Invalid number of questions. Please enter a number between 1 and " + questions.size());
            return;
        }
        if(numQuestions > questions.size()){
            numQuestions = questions.size();
        }

        List<Question> quizQuestions = new ArrayList<>(questions);
        Collections.shuffle(quizQuestions);
        quizQuestions = quizQuestions.subList(0, numQuestions);

        int totalTimeSeconds = numQuestions * 30;
        long endTime = System.currentTimeMillis() + totalTimeSeconds * 1000;

        System.out.println("Quiz started for " + userName + ". You have " + totalTimeSeconds + " seconds to complete the quiz.");
        System.out.println("Total Questions: " + numQuestions);
        System.out.println("Type A,B,C,D to answer");
        System.out.println("If time runs out quiz will get auto submitted");
        int correct_ans = 0;
        int wrong_ans = 0;
        int not_attempted = 0;
        int attempted = 0;
        for(int i=0; i<numQuestions;i++){
            long remainingMillis = endTime - System.currentTimeMillis();
            if(remainingMillis <= 0){
                System.out.println("Time is over. Quiz will be submitted automatically.");
        break;
        }
        Question q = quizQuestions.get(i);
        q.displayQuestion(i+1);
        System.out.println("Remaining time: " + (endTime - System.currentTimeMillis()) / 1000 + " seconds");
        String answer = readAnswerWithTimeout(remainingMillis);
        if(answer==null){
            System.out.println("Time is over");
            break;
        }
        answer = answer.trim().toUpperCase();
        if(answer.matches("[ABCD]")){
            attempted++;
            if(answer.charAt(0) == q.getCorrectAnswer()){
                correct_ans++;
            }
        else{
            wrong_ans++;
        }
        }
        else{
            System.out.println("Invalid answer. Question will be marked as not attempted.");
            
        }
        }
        not_attempted = numQuestions - attempted;
        Result result = new Result(userName, numQuestions, attempted, correct_ans, wrong_ans, not_attempted);

        result.displayResult();
    }
    
    private String readAnswerWithTimeout(long remainingMillis){
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<String> future = executor.submit(() -> sc.nextLine());
        try{
            return future.get(remainingMillis, TimeUnit.MILLISECONDS);
        }catch(TimeoutException e){
            future.cancel(true);
            return null;
        }catch(Exception e){
            return null;
        }finally{
            executor.shutdownNow();
        }
     }
     @SuppressWarnings("unchecked")
    private List<Question> loadQuestions() {
        File file = new File(FILE_NAME);
        if(!file.exists()){
            return new ArrayList<>();
        }
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))){
            return (List<Question>) ois.readObject();
        } catch(Exception e){
            System.out.println("Error loading questions: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    private void saveQuestions(){
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))){
            oos.writeObject(questions);
        }catch(Exception e){
            System.out.println("Error saving questions: " + e.getMessage());
        }
    }
    private int readInt(){
        while(true){
            String input = sc.nextLine();
            try{
                return Integer.parseInt(input.trim());
            }catch(NumberFormatException e){
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }
    private void addSampleQuestions(){
        questions.add(new Question("Which keyword is used to inherit in java?", "this", "super", "extends", "implements", 'C', "Programming", "Easy"));
        questions.add(new Question("What is the output of 3 + 2 * 2?", "10", "7", "8", "9", 'B', "Mathematics", "Easy"));
        questions.add(new Question("Which data structure uses LIFO (Last In First Out) principle?", "Queue", "Stack", "Linked List", "Array", 'B', "Data Structures", "Medium"));
        questions.add(new Question("What is the size of int in java?", "4 bytes", "8 bytes", "2 bytes", "1 byte", 'A', "Programming", "Easy"));

    }
    


}
