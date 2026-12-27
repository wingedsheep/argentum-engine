package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PredatoryFocus = card("Predatory Focus") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You may have creatures you control assign their combat damage this turn as though they weren't blocked."

    spell {
        effect = Effects.May(
            Effects.GrantStaticAbility(
                ability = AssignCombatDamageAsUnblocked(GroupFilter.AllCreaturesYouControl, optional = false),
                target = EffectTarget.Controller,
                gainsAbility = false,
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Instinct blood-tinted his world until he could see only one thing clearly: his prey."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98fc1314-4bf2-44f2-a016-58765eb04607.jpg"
        ruling("2006-04-01", "Will even apply to creatures that entered the battlefield after it resolved (which obviously must have Haste in order to attack).")
        ruling("2008-04-01", "When Predatory Focus resolves, you choose whether to use its effect or not. If you choose to use it, all your creatures will deal their combat damage to the planeswalker or defending player this turn whether or not they become blocked. You can't have any of them deal combat damage to creatures that block them. If you choose not to use its effect, nothing happens.")
        ruling("2008-04-01", "If a creature is attacking a planeswalker, assigning its damage as though it weren't blocked means the damage is assigned to the planeswalker, not to the defending player.")
    }
}
