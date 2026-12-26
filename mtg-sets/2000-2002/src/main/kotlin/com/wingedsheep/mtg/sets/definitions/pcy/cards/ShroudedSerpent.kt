package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShroudedSerpent = card("Shrouded Serpent") {
    manaCost = "{4}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Serpent"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, defending player may pay {4}. If that player doesn't, this " +
        "creature can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{4}"),
            suffer = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self),
            player = EffectTarget.PlayerRef(Player.DefendingPlayer),
            consequenceDescription = "Shrouded Serpent can't be blocked this turn"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Dana Knutson"
        flavorText = "Many travelers have wandered into a fog only to find that it had teeth, claws, and an appetite."
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3d9035b-b6ec-479f-b697-3e5c3110ef10.jpg?1783945788"
    }
}
