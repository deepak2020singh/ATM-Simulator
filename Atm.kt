
import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


data class Transaction(val type: String, val amount: Int, val timestamp: String)

data class User(
    val accountNumber: Int,
    var pin: Int,
    var balance: Int,
    val accountHolder: String,
    val transactionHistory: MutableList<Transaction> = mutableListOf()
)

@RequiresApi(Build.VERSION_CODES.O)
fun main() {
    val users = mutableListOf<User>()
    createUser(users)
}

@RequiresApi(Build.VERSION_CODES.O)
private fun createUser(users: MutableList<User>) {
    println("\n=== Create New Account ===")

    // Account Number Input
    println("Enter Account Number (7+ digits):")
    var accountNumber = readLine()?.trim()?.toIntOrNull()
    while (accountNumber == null || accountNumber < 1000000 || users.any { it.accountNumber == accountNumber }) {
        println("Error: Account number must be 7+ digits and unique. Try again:")
        accountNumber = readLine()?.trim()?.toIntOrNull()
    }

    // PIN Input
    println("Enter PIN (exactly 4 digits):")
    var pin = readLine()?.trim()?.toIntOrNull()
    while (pin == null || pin !in 1000..9999) {
        println("Error: PIN must be exactly 4 digits. Try again:")
        pin = readLine()?.trim()?.toIntOrNull()
    }

    // Balance Input
    println("Enter Initial Balance (non-negative):")
    var balance = readLine()?.trim()?.toIntOrNull()
    while (balance == null || balance < 0) {
        println("Error: Balance must be non-negative. Try again:")
        balance = readLine()?.trim()?.toIntOrNull()
    }

    // Account Holder Input
    println("Enter Account Holder Name:")
    var accountHolder = readLine()?.trim()
    while (accountHolder.isNullOrBlank()) {
        println("Error: Name cannot be empty. Try again:")
        accountHolder = readLine()?.trim()
    }

    // Create default users and new user
    val user = User(accountNumber, pin, balance, accountHolder)
    users.add(User(1234567, 1234, 1000, "John Doe"))
    users.add(User(2345678, 2345, 2000, "Radha Sharma"))
    users.add(user)

    println("\nAccount Created Successfully!")
    println("Account Details: $user")
    introGame(users)
}

@RequiresApi(Build.VERSION_CODES.O)
private fun introGame(users: MutableList<User>) {
    while (true) {
        println("\n=== ATM Simulator ===")
        println("1. Start ATM")
        println("2. Help")
        println("3. Quit")
        print("Select an option (1-3): ")

        when (readLine()?.trim()) {
            "1" -> login(users)
            "2" -> help()
            "3" -> {
                println("\nThank you for using ATM Simulator!")
                kotlin.system.exitProcess(0)
            }
            else -> println("Error: Invalid option. Please select 1, 2, or 3.")
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun login(users: MutableList<User>) {
    println("\n=== Login ===")
    print("Enter Account Number: ")
    val accountNumber = readLine()?.trim()?.toIntOrNull()
    print("Enter PIN: ")
    val pin = readLine()?.trim()?.toIntOrNull()

    if (accountNumber == null || pin == null) {
        println("Error: Invalid account number or PIN format.")
        return
    }

    val user = users.find { it.accountNumber == accountNumber && it.pin == pin }
    if (user == null) {
        println("Error: Incorrect account number or PIN.")
        return
    }

    println("\nWelcome, ${user.accountHolder}!")
    while (true) {
        if (startGame(user, users)) {
            break // Return to main menu
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun startGame(user: User, users: MutableList<User>): Boolean {
    println("\n=== ATM Menu ===")
    println("1. Check Balance")
    println("2. Withdraw")
    println("3. Deposit")
    println("4. Transfer Money")
    println("5. Change PIN")
    println("6. View Transaction History")
    println("7. Return to Main Menu")
    println("8. Quit")
    print("Select an option (1-8): ")

    when (readLine()?.trim()) {
        "1" -> {
            println("Current Balance: $${user.balance}")
            return false
        }
        "2" -> {
            print("Enter Amount to Withdraw: $")
            val amount = readLine()?.trim()?.toIntOrNull()
            if (amount == null || amount <= 0 || amount > user.balance) {
                println("Error: Invalid amount or insufficient funds.")
                return false
            }
            user.balance -= amount
            user.transactionHistory.add(Transaction("Withdrawal", amount, getCurrentTimestamp()))
            println("Withdrawal Successful. New Balance: $${user.balance}")
            return false
        }
        "3" -> {
            print("Enter Amount to Deposit: $")
            val amount = readLine()?.trim()?.toIntOrNull()
            if (amount == null || amount <= 0) {
                println("Error: Invalid amount.")
                return false
            }
            user.balance += amount
            user.transactionHistory.add(Transaction("Deposit", amount, getCurrentTimestamp()))
            println("Deposit Successful. New Balance: $${user.balance}")
            return false
        }
        "4" -> {
            print("Enter Recipient Account Number: ")
            val recipientAccountNumber = readLine()?.trim()?.toIntOrNull()
            val recipient = users.find { it.accountNumber == recipientAccountNumber }
            if (recipient == null || recipientAccountNumber == user.accountNumber) {
                println("Error: Invalid or same account number.")
                return false
            }
            print("Enter Amount to Transfer: $")
            val amount = readLine()?.trim()?.toIntOrNull()
            if (amount == null || amount <= 0 || amount > user.balance) {
                println("Error: Invalid amount or insufficient funds.")
                return false
            }
            user.balance -= amount
            recipient.balance += amount
            user.transactionHistory.add(Transaction("Transfer to ${recipient.accountHolder}", amount, getCurrentTimestamp()))
            recipient.transactionHistory.add(Transaction("Transfer from ${user.accountHolder}", amount, getCurrentTimestamp()))
            println("Transfer Successful. New Balance: $${user.balance}")
            return false
        }
        "5" -> {
            print("Enter New PIN (exactly 4 digits): ")
            val newPin = readLine()?.trim()?.toIntOrNull()
            if (newPin == null || newPin !in 1000..9999) {
                println("Error: PIN must be exactly 4 digits.")
                return false
            }
            user.pin = newPin
            println("PIN Changed Successfully")
            return false
        }
        "6" -> {
            println("\n=== Transaction History for ${user.accountHolder} ===")
            if (user.transactionHistory.isEmpty()) {
                println("No transactions recorded.")
            } else {
                user.transactionHistory.forEachIndexed { index, it ->
                    println("${index + 1}. ${it.timestamp}: ${it.type} - $${it.amount}")
                }
            }
            return false
        }
        "7" -> {
            println("Returning to Main Menu...")
            return true
        }
        "8" -> {
            println("\nThank you for using ATM Simulator!")
            kotlin.system.exitProcess(0)
        }
        else -> {
            println("Error: Invalid option. Please select 1-8.")
            return false
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun getCurrentTimestamp(): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    return LocalDateTime.now().format(formatter)
}

private fun help() {
    println("\n=== ATM Simulator Help ===")
    println("Welcome to the ATM Simulator! Here's how to use it:")
    println("1. Create Account: Enter a unique 7+ digit account number, a 4-digit PIN, a non-negative balance, and your name.")
    println("2. Login: Use your account number and PIN to access your account.")
    println("3. ATM Menu Options:")
    println("   - Check Balance: View your current balance.")
    println("   - Withdraw: Enter an amount to withdraw (must not exceed balance).")
    println("   - Deposit: Add funds to your account.")
    println("   - Transfer Money: Send money to another account using their account number.")
    println("   - Change PIN: Update your PIN to a new 4-digit number.")
    println("   - View Transaction History: Review your transaction records.")
    println("   - Return to Main Menu: Go back to the start screen.")
    println("   - Quit: Exit the program.")
    println("4. Input Guidelines:")
    println("   - Ensure account numbers are unique and at least 7 digits.")
    println("   - PINs must be exactly 4 digits.")
    println("   - All monetary amounts must be positive numbers.")
    println("========================")
}
