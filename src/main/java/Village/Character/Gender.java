package Village.Character;

public enum Gender {
    MALE("M"),
    FEMALE("F"),
    NON_BINARY("N-B");
    private final String sex;

    Gender(String sex){
        this.sex = sex;
    }

    public String getSex(){
        return sex;
    }

}
