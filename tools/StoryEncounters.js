// Ordered fighter groups and timer-based radio. Java owns scripted scenes and AI.
var StoryEncounters = (function() {
    var races = ['terran', 'vossk', 'nivelian', 'midorian', null, null, null, null, 'pirate', 'void'];
    function integer(n, low, high, at) {
        if (typeof n !== 'number' || n !== Math.floor(n) || n < low || n > high)
            throw 'Invalid ' + at + ': ' + n;
        return n;
    }

    function battle(row, groups, lines) {
        if (!Array.isArray(groups) || !groups.length) throw 'Missing encounter: ' + row.key;
        var enemies = [], allies = [], targets = 0, total = 0;
        groups.forEach(function(group) {
            Object.keys(group).forEach(function(field) {
                if (['relation','race','ship','formation','count','hp'].indexOf(field) < 0)
                    throw 'Unknown fighter field: ' + row.key + '.' + field;
            });
            var ally = group.relation === 'ally';
            if (!ally && group.relation !== 'enemy') throw 'Invalid relation: ' + row.key;
            var race = races.indexOf(group.race);
            if (!group.race || race < 0) throw 'Invalid fighter race: ' + row.key;
            var formation = group.formation === undefined ? 'approach' : group.formation;
            if ((ally && group.formation !== undefined) || (formation !== 'approach' && formation !== 'ambush'))
                throw 'Invalid formation: ' + row.key;
            var count = integer(group.count, 1, 2147483647, row.key + '.count');
            total = integer(total + count, 1, 2147483647, row.key + '.total');
            if (!ally) targets += count;
            (ally ? allies : enemies).push([count, race, World.id('ships', group.ship),
                'Level.' + (ally ? 'ESCORT' : formation.toUpperCase()),
                group.hp === undefined ? 0 : integer(group.hp, 1, 2147483647, row.key + '.hp')]);
        });
        if (!targets) throw 'Battle needs at least one enemy: ' + row.key;
        lines.push('            level.startBattle(' + total + ', ' + targets + ');');
        var first = 0;
        enemies.concat(allies).forEach(function(group) {
            lines.push('            level.addFighters(' + first + ', ' + group.join(', ') + ');');
            first += group[0];
        });
    }

    function emit(rows, lines) {
        lines.push('   static void encounter(Level level, int stage) {', '      switch (stage) {');
        rows.forEach(function(row, id) {
            var standard = row.key === 'defend-alioth' || row.key === 'return-to-sahi' ||
                (id >= World.keys.stages.length && row.type === 'combat');
            if (standard) {
                lines.push('         case ' + id + ':');
                battle(row, row.encounter, lines);
                lines.push('            return;');
            } else if (row.encounter !== undefined) {
                throw 'Expected a standard combat stage: ' + row.key;
            }
        });
        lines.push('      }', '   }', '   static RadioMessage[] stageRadio(int stage) {', '      switch (stage) {');
        rows.forEach(function(row, id) {
            // LevelScript directly indexes these messages during two V3 camera sequences.
            var required = row.key === 'dock-var-hastra' ? 3 : row.key === 'defend-alioth' ? 2 : 0;
            if (!required && row.radio === undefined) return;
            if (!required && id < World.keys.stages.length && row.key !== 'intercept-convoy' && row.key !== 'return-to-sahi')
                throw 'Radio belongs to a scripted scene: ' + row.key;
            if (!Array.isArray(row.radio) || row.radio.length < Math.max(1, required)) throw 'Missing radio pages: ' + row.key;
            lines.push('         case ' + id + ': return new RadioMessage[]{');
            row.radio.forEach(function(page, i) {
                Object.keys(page).forEach(function(field) {
                    if (['speaker','text','delay'].indexOf(field) < 0) throw 'Unknown radio field: ' + row.key + '.' + field;
                });
                var text = integer(page.text, 1, 1197, row.key + '.radio.text');
                var who = StoryDialogue.speaker(page.speaker);
                // Trigger 5 uses milliseconds from level start. Trigger 6 follows a previous line.
                var trigger = i && page.delay === undefined ? '6, ' + (i - 1) :
                    '5, ' + integer(page.delay === undefined ? 0 : page.delay, 0, 2147483647, row.key + '.radio.delay');
                lines.push('            new RadioMessage(' + text + ', ' + who + ', ' + trigger + '),');
            });
            lines.push('         };');
        });
        lines.push('         default: return null;', '      }', '   }');
    }

    return {emit:emit};
})();
