package com.jpmc.midascore;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Balance;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/balance")
    public Balance getBalance(@RequestParam Long userId) {

        //Look up the user in database
        UserRecord user = userRepository.findById(userId).orElse(null);

        //If user does not exist, return balace of 0
        if(user == null) {
            return new Balance(0);
        }

        //Return current Balance
        return new Balance(user.getBalance());
    }
}
