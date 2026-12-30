function updateLength() {

    const length = document.getElementById("length").value;

    document.getElementById("lengthValue").textContent = length;
}


// Generate Password
function generatePassword() {

    const length = Number(document.getElementById("length").value);

    const uppercase = document.getElementById("uppercase").checked;
    const lowercase = document.getElementById("lowercase").checked;
    const numbers = document.getElementById("numbers").checked;
    const symbols = document.getElementById("symbols").checked;

    const groups = [];

    if (uppercase) {
        groups.push("ABCDEFGHIJKLMNOPQRSTUVWXYZ");
    }

    if (lowercase) {
        groups.push("abcdefghijklmnopqrstuvwxyz");
    }

    if (numbers) {
        groups.push("0123456789");
    }

    if (symbols) {
        groups.push("!@#$%^&*()_+-=[]{}|;:,.<>?");
    }

    if (groups.length === 0) {

        alert("Please select at least one character option.");
        return;
    }

    if (length < groups.length) {

        alert("Password length must be at least " + groups.length);
        return;
    }

    const allCharacters = groups.join("");

    const passwordArray = [];

    // Include at least one character from every selected group
    groups.forEach(group => {

        passwordArray.push(
            group[crypto.getRandomValues(new Uint32Array(1))[0] % group.length]
        );

    });

    // Generate remaining characters
    while (passwordArray.length < length) {

        const random = crypto.getRandomValues(new Uint32Array(1))[0];

        passwordArray.push(
            allCharacters[random % allCharacters.length]
        );
    }

    // Shuffle password characters
    for (let i = passwordArray.length - 1; i > 0; i--) {

        const random = crypto.getRandomValues(new Uint32Array(1))[0];

        const j = random % (i + 1);

        [passwordArray[i], passwordArray[j]] =
        [passwordArray[j], passwordArray[i]];
    }

    const password = passwordArray.join("");

    document.getElementById("password").value = password;

    document.getElementById("message").textContent =
        "Password generated successfully!";

    checkStrength(password);
}


// Password Strength
function checkStrength(password) {

    let score = 0;

    if (password.length >= 8) score++;
    if (password.length >= 12) score++;
    if (/[A-Z]/.test(password)) score++;
    if (/[a-z]/.test(password)) score++;
    if (/[0-9]/.test(password)) score++;
    if (/[^A-Za-z0-9]/.test(password)) score++;

    let strength = "";
    let percentage = 0;

    if (score <= 2) {

        strength = "Weak";
        percentage = 30;

    } else if (score <= 4) {

        strength = "Medium";
        percentage = 65;

    } else {

        strength = "Strong";
        percentage = 100;
    }

    document.getElementById("strength").textContent = strength;

    document.getElementById("strengthFill").style.width =
        percentage + "%";
}


// Copy Password
async function copyPassword() {

    const password = document.getElementById("password").value;

    if (!password) {

        alert("Generate a password first!");
        return;
    }

    try {

        await navigator.clipboard.writeText(password);

        document.getElementById("message").textContent =
            "Password copied successfully!";

    } catch (error) {

        document.getElementById("message").textContent =
            "Clipboard access failed. Please copy manually.";
    }
}