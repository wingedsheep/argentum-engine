package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MtendaLion = card("Mtenda Lion") {
    manaCost = "{G}"
    colorIdentity = "UG"
    typeLine = "Creature — Cat"
    power = 2
    toughness = 1
    oracleText = "Whenever this creature attacks, defending player may pay {U}. If that player does, prevent all " +
        "combat damage that would be dealt by this creature this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana("{U}"),
            player = EffectTarget.PlayerRef(Player.DefendingPlayer),
            suffer = Effects.Nothing,
            onPaid = Effects.PreventAllDamageDealtBy(EffectTarget.Self, scope = PreventionScope.CombatOnly),
            consequenceDescription = "let this creature deal combat damage as normal"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "230"
        artist = "Stuart Griffin"
        flavorText = "\"The lion drank that lake right up! In thanks, he gave Siti the power to speak with lions and make them leave the goats alone.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb05cf5b-2a0d-432a-b8e7-10335c2a18e8.jpg?1783947062"
    }
}
