package com.example.textile;

public class ProfileResponse {
    private String status;
    private ProfileData data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ProfileData getData() {
        return data;
    }

    public void setData(ProfileData data) {
        this.data = data;
    }

    public static class ProfileData {
        private int user_id;
        private String username;
        private String email;
        private String profile_image;
        private String member_since;
        private String account_created;

        public int getUser_id() {
            return user_id;
        }

        public void setUser_id(int user_id) {
            this.user_id = user_id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getProfile_image() {
            return profile_image;
        }

        public void setProfile_image(String profile_image) {
            this.profile_image = profile_image;
        }

        public String getMember_since() {
            return member_since;
        }

        public void setMember_since(String member_since) {
            this.member_since = member_since;
        }

        public String getAccount_created() {
            return account_created;
        }

        public void setAccount_created(String account_created) {
            this.account_created = account_created;
        }
    }
}