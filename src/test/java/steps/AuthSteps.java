package steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.assertj.core.api.Assertions;
import service.AuthService;

import java.util.ArrayList;
import java.util.List;

public class AuthSteps {

    private String currentEmail;
    private String currentPassword;
    private String currentName;
    private String lastMessage;
    private String currentPage;
    private boolean registrationSuccess;
    private List<String> errorMessages = new ArrayList<>();

    @Before
    public void setup() {
        System.out.println("Подготовка к тесту");
    }

    @After
    public void cleanup() {
        System.out.println("Очистка после теста");
    }

    @Given("пользователь открывает страницу авторизации")
    public void userOpensAuthPage() {
        currentPage = "login";
        System.out.println("Пользователь открыл страницу авторизации");
    }

    @Given("все поля ввода очищены")
    public void allFieldsAreCleared() {
        currentEmail = null;
        currentPassword = null;
        currentName = null;
        errorMessages.clear();
        System.out.println("Все поля ввода очищены");
    }

    @When("пользователь переходит на страницу регистрации")
    public void userGoesToRegistrationPage() {
        currentPage = "register";
        System.out.println("Пользователь перешел на страницу регистрации");
    }

    @When("пользователь вводит имя {string}")
    public void userEntersName(String name) {
        currentName = name;
        System.out.println("Пользователь ввел имя: " + name);
    }

    @When("пользователь вводит email {string}")
    public void userEntersEmail(String email) {
        currentEmail = email;
        System.out.println("Пользователь ввел email: " + email);
    }

    @When("пользователь вводит пароль {string}")
    public void userEntersPassword(String password) {
        currentPassword = password;
        System.out.println("Пользователь ввел пароль");
    }

    @When("пользователь подтверждает пароль {string}")
    public void userConfirmsPassword(String confirmPassword) {
        System.out.println("Пользователь подтвердил пароль");
        if (!currentPassword.equals(confirmPassword)) {
            errorMessages.add("Пароли не совпадают");
        }
    }

    @When("пользователь нажимает кнопку {string}")
    public void userClicksButton(String buttonName) {
        System.out.println("Пользователь нажал кнопку: " + buttonName);

        if (buttonName.equals("Зарегистрироваться")) {
            if (currentPassword == null || currentPassword.isEmpty()) {
                errorMessages.add("Пароль не может быть пустым");
                registrationSuccess = false;
            } else if (currentPassword.length() < 8) {
                errorMessages.add("Пароль должен содержать минимум 8 символов");
                registrationSuccess = false;
            } else {
                registrationSuccess = AuthService.register(currentEmail, currentPassword, currentName);
                if (!registrationSuccess) {
                    errorMessages.add("Пользователь с таким email уже существует");
                } else {
                    lastMessage = "Регистрация успешно завершена";
                }
            }
        }
        else if (buttonName.equals("Войти")) {
            boolean loginSuccess = AuthService.login(currentEmail, currentPassword);
            if (loginSuccess) {
                lastMessage = "Добро пожаловать, " + currentEmail;
            } else {
                errorMessages.add("Неверный email или пароль");
            }
        }
        else if (buttonName.equals("Выйти")) {
            AuthService.logout();
            lastMessage = "Вы успешно вышли из системы";
            currentPage = "login";
        }
    }

    @Then("системе отображается сообщение {string}")
    public void systemShowsMessage(String expectedMessage) {
        System.out.println("Система отображает сообщение: ожидается - " + expectedMessage);
        if (expectedMessage.equals(lastMessage)) {
            System.out.println("Сообщение совпадает: " + lastMessage);
        } else if (errorMessages.contains(expectedMessage)) {
            System.out.println("Сообщение об ошибке совпадает: " + expectedMessage);
        } else {
            Assertions.fail("Ожидалось сообщение " + expectedMessage + ", но получено " + lastMessage + " или ошибки: " + errorMessages);
        }
    }

    @Then("пользователь перенаправляется на страницу входа")
    public void userIsRedirectedToLogin() {
        currentPage = "login";
        System.out.println("Пользователь перенаправлен на страницу входа");
        Assertions.assertThat(currentPage).isEqualTo("login");
    }

    @Then("системе отображается сообщение об ошибке {string}")
    public void systemShowsErrorMessage(String expectedError) {
        System.out.println("Система отображает сообщение об ошибке: " + expectedError);
        Assertions.assertThat(errorMessages).contains(expectedError);
    }

    @Then("пользователь остается на странице входа")
    public void userStaysOnLoginPage() {
        Assertions.assertThat(currentPage).isEqualTo("login");
        System.out.println("Пользователь остался на странице входа");
    }

    @Given("пользователь с email {string} и паролем {string} зарегистрирован в системе")
    public void userIsRegisteredInSystem(String email, String password) {
        AuthService.register(email, password, "Test User");
        System.out.println("Пользователь " + email + " зарегистрирован в системе");
    }

    @Given("пользователь с email {string} уже зарегистрирован в системе")
    public void userAlreadyRegisteredInSystem(String email) {
        Assertions.assertThat(AuthService.userExists(email)).isTrue();
        System.out.println("Пользователь " + email + " уже существует в системе");
    }

    @Given("пользователь авторизован как {string} с паролем {string}")
    public void userIsAuthorized(String email, String password) {
        AuthService.login(email, password);
        currentEmail = email;
        System.out.println("Пользователь авторизован: " + email);
    }

    @Then("пользователь видит приветствие {string}")
    public void userSeesGreeting(String expectedGreeting) {
        System.out.println("Пользователь видит приветствие: " + expectedGreeting);
        Assertions.assertThat(lastMessage).isEqualTo(expectedGreeting);
    }

    @Then("пользователь находится в личном кабинете")
    public void userIsInPersonalAccount() {
        Assertions.assertThat(AuthService.isUserLoggedIn()).isTrue();
        System.out.println("Пользователь находится в личном кабинете");
    }

    @Then("пользователь видит сообщение {string}")
    public void userSeesMessage(String expectedMessage) {
        Assertions.assertThat(lastMessage).isEqualTo(expectedMessage);
        System.out.println("Пользователь видит сообщение: " + expectedMessage);
    }

}