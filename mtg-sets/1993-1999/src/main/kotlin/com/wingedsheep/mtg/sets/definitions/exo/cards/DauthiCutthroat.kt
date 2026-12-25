package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DauthiCutthroat = card("Dauthi Cutthroat") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dauthi Minion"
    power = 1
    toughness = 1
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "{1}{B}, {T}: Destroy target creature with shadow."

    keywords(Keyword.SHADOW)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Tap)
        val t = target(TargetFilter.Creature.withKeyword(Keyword.SHADOW))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Dermot Power"
        flavorText = "In their twisted logic, to empty the shadow world is to escape it."
        imageUri = "https://cards.scryfall.io/normal/front/1/2/127b8994-fff8-4500-8ab4-244eeb3ed110.jpg?1783946519"
        ruling("2021-03-19", "Once a creature has been blocked, that creature remains blocked and will deal and be dealt combat damage even if it gains or loses shadow or if the blocking creature gains or loses shadow.")
        ruling("2021-03-19", "If an attacking creature has multiple evasion abilities, such as shadow and flying, a creature can block it only if that creature satisfies all of the appropriate evasion abilities.")
        ruling("2021-03-19", "Multiple instances of shadow on the same creature are redundant.")
    }
}
