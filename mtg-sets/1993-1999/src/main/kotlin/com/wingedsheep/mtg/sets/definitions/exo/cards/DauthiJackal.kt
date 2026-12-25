package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DauthiJackal = card("Dauthi Jackal") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dauthi Jackal"
    power = 2
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "{B}{B}, Sacrifice this creature: Destroy target blocking creature."

    keywords(Keyword.SHADOW)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}{B}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature.blocking())
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Adam Rex"
        flavorText = "\"All Dauthi are jackals, regardless of breed.\"\n—Lyna, Soltari emissary"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/419871bc-f036-4244-8b6c-3857ebe993f3.jpg?1783946519"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
        ruling("2004-10-04", "This creature does not have to be an attacker or blocker to use its ability.")
    }
}
