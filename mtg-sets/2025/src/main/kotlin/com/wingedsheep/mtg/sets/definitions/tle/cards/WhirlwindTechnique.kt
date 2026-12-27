package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WhirlwindTechnique = card("Whirlwind Technique") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Lesson"
    oracleText = "Target player draws two cards, then discards a card.\n" +
        "Airbend up to two target creatures. (To airbend a creature, exile it. While it's exiled, its owner " +
        "may cast it for {2} rather than its mana cost.)"

    spell {
        val player = target(Targets.Player)
        targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.DrawCards(2, player) then
            Effects.Discard(1, player) then
            Effects.Airbend()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Robin Olausson"
        flavorText = "Airbenders employ negative jing in combat, preferring to blow their opponents back instead of fighting."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d05c852c-09d2-40ad-afed-4c781fde4e72.jpg?1783904827"
        ruling("2025-10-02", "If the spell you cast has {X} in its mana cost, you must choose 0 as the value of X.")
        ruling("2025-10-02", "Tokens exiled this way will cease to exist and cannot be cast.")
        ruling("2025-10-02", "To airbend one or more permanents and/or spells means to exile each of those objects. For each card exiled this way, for as long as it's exiled, its owner may cast it from exile by paying {2} rather than paying its mana cost.")
        ruling("2025-10-02", "Lands exiled this way cannot be played from exile. (Lands that were animated by earthbend will be returned to the battlefield tapped when they're exiled.)")
        ruling("2025-10-02", "Since you are using an alternative cost to cast a spell from exile this way, you can't pay any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, you must pay those.")
    }
}
