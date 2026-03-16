package bg.sofia.uni.fmi.mjt.jobmatch.model.entity;

import bg.sofia.uni.fmi.mjt.jobmatch.utility.ValidationUtility;

public record Employer(String companyName, String email) {
    public Employer {
        ValidationUtility.requireNonBlankOrNull(companyName, "Company Name");
        ValidationUtility.requireNonBlankOrNull(email, "Email");
    }
}
