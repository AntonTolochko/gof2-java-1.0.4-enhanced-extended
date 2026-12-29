// JDK 8: jjs tools/World.js tools/StoryDialogue.js tests/CheckStoryDialogue.js
(function() {
    var Files = java.nio.file.Files, Paths = java.nio.file.Paths;
    function expect(ok, label) { if (!ok) throw 'Dialogue: ' + label; }
    var rows = World.keys.stages.map(function(key) {
        var file = Paths.get('data/missions/campaign', key + '.json');
        var row = JSON.parse(String(new java.lang.String(Files.readAllBytes(file), 'UTF-8')));
        row.key = key;
        return row;
    });
    var stock = StoryDialogue.compile(rows);
    // Exact speaker and text indices from V3, including all empty {0,0} pages.
    var original = JSON.stringify([stock.briefing, stock.success]);
    var digest = java.security.MessageDigest.getInstance('SHA-256').digest(new java.lang.String(original).getBytes('UTF-8'));
    expect(String(new java.math.BigInteger(1, digest).toString(16)) ===
           'c1fcf2925f11f02389cbe88d71aacd4d8e98f1665167d8a52ea1b42e64a58741', 'stock dialogue changed');
    expect(stock.texts.length === 0 && stock.success[45][1] === 0, 'V3 end marker');

    rows.push({key:'test', briefing:[{speaker:'keith', text:'Test.'}, {speaker:'khador', text:1104}]});
    var test = StoryDialogue.compile(rows);
    expect(String(test.briefing[46]) === '0,-1,20,1104' && test.texts[0] === 'Test.', 'inline and stock text');
    expect(String(test.success[46]) === '16,97', 'default success prompt for added missions');
    expect(String(StoryDialogue.compile([{key:'defend-alioth'}]).success[0]) === '16,97', 'missing success in a V3 battle');
    function reject(page, reason) {
        try {
            StoryDialogue.compile([{key:'test', success:[page]}]);
        } catch (e) {
            if (String(e).indexOf(reason) >= 0) return;
            throw e;
        }
        throw 'Accepted invalid dialogue: ' + JSON.stringify(page);
    }
    reject({speaker:'missing', text:1}, 'speaker');
    reject({speaker:22, text:1}, 'speaker');
    reject({speaker:'brent', text:1198}, 'text ID');
    reject({speaker:'brent', text:0}, 'text ID');
    reject({speaker:'brent', text:'  '}, 'printable');
    reject({speaker:'brent', text:'Hi\n'}, 'printable');
    print('PASS: 42 briefing and 265 success pages, empty slots, custom text and dialogue validation');
})();
