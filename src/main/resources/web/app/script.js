document.addEventListener('DOMContentLoaded', function () {
    var form = document.getElementById('survey-form');
    var alreadyAnswered = document.getElementById('already-answered');

    // Si déjà répondu, on masque le formulaire.
    if (form && alreadyAnswered && localStorage.getItem('sqq_agora_2027_done')) {
        form.classList.add('hidden');
        alreadyAnswered.classList.remove('hidden');
        return;
    }

    if (!form) {
        return;
    }

    // Groupes de cases à cocher obligatoires : au moins une case cochée par groupe.
    // HTML ne sait pas le faire nativement, on passe par setCustomValidity sur la 1re case.
    function checkGroups() {
        var names = {};
        form.querySelectorAll('input[type="checkbox"][data-required-group]').forEach(function (cb) {
            names[cb.name] = true;
        });
        Object.keys(names).forEach(function (name) {
            var boxes = form.querySelectorAll('input[type="checkbox"][name="' + name + '"]');
            var anyChecked = Array.prototype.some.call(boxes, function (b) { return b.checked; });
            boxes[0].setCustomValidity(anyChecked ? '' : 'Coche au moins une réponse.');
        });
    }

    // Champ obligatoire seulement si l'option « Autre » du groupe radio associé est cochée.
    function checkConditional() {
        form.querySelectorAll('[data-required-if]').forEach(function (field) {
            var other = form.querySelector('input[name="' + field.dataset.requiredIf + '"][value="AUTRE"]');
            field.required = !!(other && other.checked);
        });
    }

    // Retour visible sur les questions manquantes : les pastilles de note ont un bouton radio
    // invisible, sur lequel le navigateur n'affiche pas toujours son info-bulle.
    var scrolled = false;
    form.addEventListener('invalid', function (e) {
        var fieldset = e.target.closest('fieldset');
        if (!fieldset) {
            return;
        }
        fieldset.classList.add('is-invalid');
        if (!scrolled) {
            scrolled = true;
            fieldset.scrollIntoView({ behavior: 'smooth', block: 'center' });
            setTimeout(function () { scrolled = false; }, 0);
        }
    }, true);

    form.addEventListener('change', function (e) {
        checkGroups();
        checkConditional();
        var fieldset = e.target.closest('fieldset');
        if (fieldset && !fieldset.querySelector(':invalid')) {
            fieldset.classList.remove('is-invalid');
        }
    });
    checkGroups();
    checkConditional();

    // Marque comme répondu à l'envoi (l'évènement submit n'a lieu que si le formulaire est valide).
    form.addEventListener('submit', function () {
        localStorage.setItem('sqq_agora_2027_done', '1');
    });
});
