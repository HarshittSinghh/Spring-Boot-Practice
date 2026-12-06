class Laptop{
    public void code(){
        System.out.println("Code, Compile, Run");
    }
}

class Developer{
    public void devApp(Laptop lap){
        // System.out.println("coding....");
        lap.code();
    }
}

class Main{
    public static void main(String[] args) {

        Laptop lap = new Laptop();
        Developer d = new Developer();
        d.devApp(lap);
    }
}













// interface Animals{
//     public void Eat();
    
//     public void Legs();

//     public void Sound();
// }

// interface FourLeg extends Animals{

// }

// class Cat implements FourLeg{

//     @Override 
//     public void Eat(){
//         System.out.println("Fish");
//     }

//     @Override
//     public void Legs() {
//         System.out.println("4 Legs");
//     }

//     @Override
//     public void Sound() {
//         System.out.println("Meoww Meoww");
//     }
// }

// class Dog implements FourLeg{

//     @Override 
//     public void Eat(){
//         System.out.println("Chicken");
//     }

//     @Override
//     public void Legs() {
//         System.out.println("4 Legs");
//     }

//     @Override
//     public void Sound() {
//         System.out.println("Woff Woff");
//     }
// }
