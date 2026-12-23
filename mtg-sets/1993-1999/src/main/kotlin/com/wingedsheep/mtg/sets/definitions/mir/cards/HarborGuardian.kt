package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HarborGuardian = card("Harbor Guardian") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Gargoyle"
    power = 3
    toughness = 4
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Whenever this creature attacks, defending player may draw a card."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val defender = EffectTarget.PlayerRef(Player.DefendingPlayer)
        effect = Effects.May(Effects.DrawCards(1, defender), decisionMaker = defender)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "266"
        artist = "Stuart Beel"
        flavorText = "\"Our guardian levies a tax on all traders. Wise travelers pay with a minimum of fuss.\"\n—Qhattib, Vizier of Amiqat"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78a2359f-6586-42a6-a855-c0049b448cb9.jpg?1783947053"
    }
}
