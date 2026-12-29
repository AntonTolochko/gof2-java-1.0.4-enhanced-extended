// Dialogue and radio use V3 name slots 819..840 and the matching portrait indices.
var StoryDialogue = (function() {
    var speakers = ['keith', 'brent', 'gunant', 'norris', 'mkkt-bkkt', 'tommy', 'carla', 'errkt', 'jean',
                    'pirate-chief', 'pirate-1', 'pirate-2', 'security-man', 'security-woman', 'kidnapper',
                    'computer', 'info', 'story', 'terran-officer', 'void', 'khador', 'midorian'];

    function speaker(name) {
        var index = typeof name === 'number' ? name : speakers.indexOf(name);
        if (index !== Math.floor(index) || index < 0 || index >= speakers.length)
            throw 'Unknown story speaker: ' + name;
        return index;
    }

    function compile(rows) {
        var texts = [];
        function pagesFor(row, field) {
            var label = row.key + '.' + field;
            var pages = row[field] === undefined ? [] : row[field];
            if (!Array.isArray(pages)) throw 'Expected dialogue pages: ' + label;
            if (!pages.length) {
                // Only V3 scene transitions bypass the normal success dialogue.
                if (field === 'success' && ['intro', 'salvage-at-sahi', 'enter-dima-wormhole',
                        'find-wormhole', 'complete'].indexOf(row.key) < 0) return [speaker('info'), 97];
                return [0, 0];
            }
            var result = [];
            pages.forEach(function(page, i) {
                var at = label + '[' + i + ']';
                if (!page || typeof page !== 'object' || Object.keys(page).length !== 2)
                    throw 'Expected speaker and text: ' + at;
                var text = page.text;
                if (typeof text === 'string') {
                    // Inline lines use negative indices, leaving the V3 language table untouched.
                    if (!/^[ -~]+$/.test(text) || !text.trim() || text.length > 1024 || texts.length >= 32768)
                        throw 'Expected printable dialogue text (1..1024): ' + at;
                    text = -texts.push(text);
                } else if (typeof text !== 'number' || text !== Math.floor(text) || text < 1 || text >= 1198) {
                    throw 'Invalid dialogue text ID: ' + at;
                }
                result.push(speaker(page.speaker), text);
            });
            return result;
        }
        var briefing = rows.map(function(row) { return pagesFor(row, 'briefing'); });
        var success = rows.map(function(row) { return pagesFor(row, 'success'); });
        return {briefing:briefing, success:success, texts:texts};
    }

    function emit(rows, lines) {
        var result = compile(rows);
        ['briefing', 'success'].forEach(function(field) {
            var name = field === 'briefing' ? 'BRIEFINGS' : 'SUCCESSES';
            lines.push('   static final short[][] ' + name + ' = {');
            result[field].forEach(function(pages) {
                lines.push('      {' + pages.join(',') + '},');
            });
            lines.push('   };');
        });
        lines.push('   static final String[] DIALOGUE_TEXTS = {' + result.texts.map(function(s) { return JSON.stringify(s); }).join(',') + '};');
    }

    return {speaker:speaker, speakers:speakers, compile:compile, emit:emit};
})();
