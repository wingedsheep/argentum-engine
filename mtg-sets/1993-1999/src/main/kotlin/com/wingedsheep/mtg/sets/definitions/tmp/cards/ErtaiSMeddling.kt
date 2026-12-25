package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ErtaiSMeddling = card("Ertai's Meddling") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "X can't be 0.\n" +
        "Target spell's controller exiles it with X delay counters on it.\n" +
        "At the beginning of each of that player's upkeeps, if that card is exiled, remove a delay counter " +
        "from it. If the card has no delay counters on it, the player puts it onto the stack as a copy of " +
        "the original spell."

    spell {
        xMinimum = 1
        target(TargetFilter.SpellOnStack)
        effect = Effects.ExileTargetSpell(delayCounters = DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Steve Luke"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35c7e7fa-1493-4ef8-9cdb-b02b07a1ad85.jpg?1783946657"
        ruling("2013-04-15", "If Ertai's Meddling is used to copy an arcane spell that had effects spliced onto it, it will create a spell with all of those effects. That spell's controller will not be able to splice additional effects onto the spell, since they did not re-cast the spell and instead simply put it back onto the stack.")
        ruling("2013-04-15", "Ertai's Meddling has the spell's controller put the spell back onto the stack; it does not have its controller cast the spell again. Anything that triggers off of casting spells, such as Contemplation , won't trigger. Simillarly, effects that count spells that are cast (like Rule of Law) or prevent spells from being cast (like Iona, Shield of Emeria) won't count or affect the copy that is put onto the stack since the copy wasn't cast.")
        ruling("2011-01-22", "If the spell was cast using flashback, Ertai's Meddling will still exile it with delay counters on it. When the card is returned to the stack, it still \"remembers\" the flashback cost was originally paid. It'll be exiled when it resolves or otherwise leaves the stack.")
        ruling("2008-04-01", "This now exiles the spell as part of Ertai's Meddling's resolution, instead of waiting for the targeted spell to start resolving.")
        ruling("2004-10-04", "Once it is put back on the stack, it is a \"new\" spell again and can be countered or even targeted by another Ertai's Meddling.")
        ruling("2004-10-04", "Note that a delayed spell that targets another spell won't resolve when it resolves since it will find that its target is no longer on the stack.")
        ruling("2004-10-04", "If Ertai's Meddling is used to copy a spell being cast face down due to Morph ability, the spell will create a face up, 2/2, colorless, nameless creature with no text. This may be a little counter-intuitive, because you might expect the card to enter face down like it would have when originally cast, but Ertai's Meddling copies only the original spell and not the entire card the spell represented.")
        ruling("2004-10-04", "A targeted spell which is delayed will still succeed even if its target has phased out and back in again.")
        ruling("2004-10-04", "Ertai's Meddling can't be cast through any way that doesn't pay its mana cost. This is because the X in the Meddling's mana cost can't be 0, but effects that allow spells to be cast without paying their mana costs set X to 0.")
        ruling("2004-10-04", "If a copy of a spell (one that has no card representing it) is affected by Ertai's Meddling, the spell ceases to exist when exiled. It will not gain counters and will not be put back on the stack.")
    }
}
