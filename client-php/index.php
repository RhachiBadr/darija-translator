<?php
$apiUrl = getenv('DARIJA_API_URL')
    ?: 'http://localhost:8080/darija-translator-1.0-SNAPSHOT/api/translator/translate';
$user = getenv('DARIJA_USER') ?: '';
$pass = getenv('DARIJA_PASSWORD') ?: '';

$text = trim($_POST['text'] ?? '');
$translation = null;
$error = null;

if ($_SERVER['REQUEST_METHOD'] === 'POST' && $text !== '') {
    $ch = curl_init($apiUrl);
    curl_setopt_array($ch, [
        CURLOPT_POST           => true,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER     => ['Content-Type: application/json'],
        CURLOPT_POSTFIELDS     => json_encode(['text' => $text], JSON_UNESCAPED_UNICODE),
        CURLOPT_HTTPAUTH       => CURLAUTH_BASIC,
        CURLOPT_USERPWD        => "$user:$pass",
        CURLOPT_TIMEOUT        => 40,
    ]);
    $body   = curl_exec($ch);
    $status = curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
    $curlError = curl_error($ch);

    if ($body === false) {
        $error = "Serveur injoignable : $curlError";
    } elseif ($status === 401) {
        $error = "Identifiants incorrects (401).";
    } elseif ($status !== 200) {
        $error = "Erreur du serveur ($status).";
    } else {
        $data = json_decode($body, true);
        $translation = $data['translation'] ?? 'Réponse inattendue.';
    }
}
?>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Darija Translator - client PHP</title>
    <style>
        body { font-family: system-ui, sans-serif; max-width: 640px; margin: 40px auto; padding: 0 16px; }
        textarea { width: 100%; height: 120px; padding: 8px; box-sizing: border-box; font: inherit; }
        button { margin-top: 8px; padding: 8px 16px; cursor: pointer; }
        .result { margin-top: 20px; padding: 12px; border: 1px solid #ccc; border-radius: 6px;
                  font-size: 22px; line-height: 1.7; }
        .error { color: #b00020; margin-top: 16px; }
    </style>
</head>
<body>
    <h1>Traduction vers la Darija</h1>
    <form method="post">
        <textarea name="text" placeholder="Écris ton texte ici..."><?= htmlspecialchars($text) ?></textarea>
        <button type="submit">Traduire</button>
    </form>

    <?php if ($error): ?>
        <p class="error"><?= htmlspecialchars($error) ?></p>
    <?php endif; ?>

    <?php if ($translation): ?>
        <div class="result" dir="auto" lang="ar"><div class="result" dir="rtl" lang="ar"><?= htmlspecialchars($translation) ?></div>
    <?php endif; ?>
</body>
</html>