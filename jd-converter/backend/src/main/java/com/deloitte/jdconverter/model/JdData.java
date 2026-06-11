package com.deloitte.jdconverter.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * Structured data extracted from any uploaded Job Description (PDF or DOCX).
 * Fields map directly to the sections in the Deloitte JD template.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class JdData {

    // ── Header / breadcrumb ──────────────────────────────────────────────────
    /** e.g. "Technology", "Risk Advisory", "Consulting" */
    private String function;

    /** e.g. "Data & Analytics", "Cyber", "Cloud" */
    private String serviceArea;

    /** e.g. "Big Data Platforms", "Crisis Resilience" */
    private String subServiceArea;

    /** e.g. "Senior Analyst", "Assistant Manager" */
    private String roleTitle;

    /** e.g. "P3", "AM", "Manager" */
    private String jobLevel;

    // ── Body sections ────────────────────────────────────────────────────────
    /** 2-3 sentence description of the team */
    private String teamDescription;

    /** Legacy field kept for backward compatibility */
    private String workProfile;

    /** 1-2 sentence summary of what the role does */
    private String roleDescription;

    /** List of bullet-point responsibilities */
    private List<String> responsibilities;

    /** List of required skills / qualifications */
    private List<String> desiredQualifications;

    // ── Desired qualifications section ───────────────────────────────────────
    /** e.g. "4+ years in data engineering", "3-6 years total" */
    private String experience;

    /** e.g. "Bachelor's degree in Computer Science or equivalent" */
    private String education;

    /** e.g. ["CISSP", "AWS Certified Solutions Architect"] */
    private List<String> certifications;

    // ── Location ─────────────────────────────────────────────────────────────
    /** e.g. "PAN India", "Bengaluru / Mumbai" */
    private String location;

    /** e.g. "Hybrid", "Remote", "In-office" */
    private String wayOfWorking;

    // ════════════════════════════════════════════════════════════════════════
    //  Getters & Setters
    // ════════════════════════════════════════════════════════════════════════

    public String getFunction()                     { return function; }
    public void   setFunction(String function)      { this.function = function; }

    public String getServiceArea()                  { return serviceArea; }
    public void   setServiceArea(String serviceArea){ this.serviceArea = serviceArea; }

    public String getSubServiceArea()               { return subServiceArea; }
    public void   setSubServiceArea(String s)       { this.subServiceArea = s; }

    public String getRoleTitle()                    { return roleTitle; }
    public void   setRoleTitle(String roleTitle)    { this.roleTitle = roleTitle; }

    public String getJobLevel()                     { return jobLevel; }
    public void   setJobLevel(String jobLevel)      { this.jobLevel = jobLevel; }

    public String getTeamDescription()              { return teamDescription; }
    public void   setTeamDescription(String t)      { this.teamDescription = t; }

    public String getWorkProfile()                  { return workProfile; }
    public void   setWorkProfile(String workProfile){ this.workProfile = workProfile; }

    public String getRoleDescription()              { return roleDescription; }
    public void   setRoleDescription(String r)      { this.roleDescription = r; }

    public List<String> getResponsibilities()       { return responsibilities; }
    public void setResponsibilities(List<String> r) { this.responsibilities = r; }

    public List<String> getDesiredQualifications()  { return desiredQualifications; }
    public void setDesiredQualifications(List<String> d) { this.desiredQualifications = d; }

    public String getExperience()                   { return experience; }
    public void   setExperience(String experience)  { this.experience = experience; }

    public String getEducation()                    { return education; }
    public void   setEducation(String education)    { this.education = education; }

    public List<String> getCertifications()         { return certifications; }
    public void setCertifications(List<String> c)   { this.certifications = c; }

    public String getLocation()                     { return location; }
    public void   setLocation(String location)      { this.location = location; }

    public String getWayOfWorking()                 { return wayOfWorking; }
    public void   setWayOfWorking(String w)         { this.wayOfWorking = w; }
}