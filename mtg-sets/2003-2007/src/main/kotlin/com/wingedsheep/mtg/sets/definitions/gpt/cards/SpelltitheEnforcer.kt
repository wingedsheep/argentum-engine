package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpelltitheEnforcer = card("Spelltithe Enforcer") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elephant Wizard"
    power = 3
    toughness = 3
    oracleText = "Whenever an opponent casts a spell, that player sacrifices a permanent of their choice unless they pay {1}."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        val caster = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{1}"),
            suffer = Effects.Sacrifice(GameObjectFilter.Permanent, target = caster),
            player = caster,
            consequenceDescription = "sacrifice a permanent",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Greg Staples"
        flavorText = "His assistants calculate the amount of the tribute. He measures out the punishment for delinquency."
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0dd5682a-ca93-4b5f-af21-e1ff4439361b.jpg"
    }
}
