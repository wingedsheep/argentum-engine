package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MassOfMysteries = card("Mass of Mysteries") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Elemental"
    power = 5
    toughness = 5
    oracleText = "First strike, vigilance, trample\n" +
        "At the beginning of combat on your turn, another target Elemental you control gains myriad until " +
        "end of turn. (Whenever it attacks, for each opponent other than defending player, you may create " +
        "a token copy that's tapped and attacking that player or a planeswalker they control. Exile the " +
        "tokens at end of combat.)"

    keywords(Keyword.FIRST_STRIKE, Keyword.VIGILANCE, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val t = target(TargetFilter(GameObjectFilter.Permanent.youControl().withSubtype("Elemental")).other())
        effect = Effects.GrantKeyword(Keyword.MYRIAD, t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "3"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/871decb1-82e7-48f7-84be-96dde2d35770.jpg?1783904606"
        ruling("2025-11-17", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
        ruling("2025-11-17", "Any \"enters\" abilities of the copied creature will trigger when the tokens enter. Any \"as [this creature] enters\" or \"[this creature] enters with\" abilities of the copied creature will also work.")
        ruling("2025-11-17", "You choose whether each token is attacking the player or a planeswalker they control as the token is created. If it's attacking a planeswalker, you choose which one. You can't have any of the tokens attack a battle.")
        ruling("2025-11-17", "If an instance of myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it's attacking the player or a planeswalker they control.")
        ruling("2025-11-17", "Although the tokens enter attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won't trigger, including the myriad ability of the tokens. If there are any costs to have a creature attack, those costs won't apply to the tokens.")
        ruling("2025-11-17", "The term \"defending player\" in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking, the controller of the planeswalker it was attacking, or the protector of the battle it was attacking at the time the ability resolves. If that creature is no longer attacking, it refers to the appropriate player based on who or what the creature was last attacking.")
        ruling("2025-11-17", "The tokens created by a single instance of myriad all enter at the same time.")
        ruling("2025-11-17", "Each token copies exactly what was printed on the original creature and nothing else. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
    }
}
