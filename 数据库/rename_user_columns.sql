ALTER TABLE `user` CHANGE `userId` `user_id` INT(11) NOT NULL AUTO_INCREMENT;
ALTER TABLE `user` CHANGE `userName` `username` VARCHAR(20) NOT NULL;
ALTER TABLE `user` CHANGE `userPassword` `password` VARCHAR(20) NOT NULL;