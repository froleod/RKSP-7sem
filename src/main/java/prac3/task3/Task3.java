package prac3.task3;

import io.reactivex.rxjava3.core.Observable;

import java.util.Random;

public class Task3 {


    static class UserFriend {
        int userId;
        int friendId;

        public UserFriend(int userId, int friendId) {
            this.userId = userId;
            this.friendId = friendId;
        }

        @Override
        public String toString() {
            return "User " + userId + " -> Friend " + friendId;
        }
    }

    private static UserFriend[] userFriends;

    static Observable<UserFriend> getFriends(int userId) {
        return Observable.fromArray(userFriends)
                .filter(userFriend -> userFriend.userId == userId);
    }

    public static void main(String[] args) {
        Random random = new Random();

        userFriends = new UserFriend[20];
        for (int i = 0; i < userFriends.length; i++) {
            userFriends[i] = new UserFriend(1 + random.nextInt(5), 1 + random.nextInt(10));
        }

        for (UserFriend userFriend : userFriends) {
            System.out.println(userFriend);
        }

        Integer[] userIds = {1,2,3,4,5};

        System.out.println("---");
        Observable.fromArray(userIds)
                .flatMap(Task3::getFriends)
                .subscribe(System.out::println);

    }
}
