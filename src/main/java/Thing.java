public class Thing implements Comparable<Thing>{
    public String name;//不public无法让mongodb读取，也就不能用POJO
    public int className;
    public int quantity;

    public Thing(){// Please ensure the class has a public, empty constructor with no arguments
    }

    public Thing(String name, int className){
        this.name = name;
        this.className = className;
    }

    public Thing(String name, int className, int quantity){
        this.name = name;
        this.className = className;
        this.quantity = quantity;
    }

    public int compareTo(Thing thing){
        return this.name.compareTo(thing.name);
    }

    public String getClassRealName(int className){
        if (className == 1) return this.name.substring(0, this.name.indexOf("@"));
        else if (className == 2) return this.name.substring(this.name.indexOf("@") + 1, this.name.lastIndexOf("@"));
        else return this.name.substring(this.name.lastIndexOf("@") + 1);
    }


    @Override
    public String toString() {
        return "Thing [name=" + name + ", className=" + className + ", quantity=" + quantity + "]";
    }
}
