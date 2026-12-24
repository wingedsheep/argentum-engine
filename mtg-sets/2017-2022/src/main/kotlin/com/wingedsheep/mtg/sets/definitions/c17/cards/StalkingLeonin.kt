package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StalkingLeonin = card("Stalking Leonin") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Cat Archer"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, secretly choose an opponent.\n" +
        "Reveal the player you chose: Exile target creature that's attacking you if it's controlled by the " +
        "chosen player. Activate only once."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ChooseOpponent(prompt = "Secretly choose an opponent", secret = true)
    }

    activatedAbility {
        cost = Costs.RevealChosenOpponent
        val t = target(TargetFilter(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)))
        effect = Effects.If(
            Conditions.PlayerIs(Player.ControllerOf("that creature", t), Player.ChosenOpponent),
            Effects.Exile(t),
        )
        restrictions = listOf(ActivationRestriction.Once)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Zoltan Boros"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb103c2d-d766-473e-a2d2-3eb75a3ad052.jpg?1783935949"
        ruling("2017-08-25", "If you didn't choose an opponent when Stalking Leonin entered the battlefield, you can't pay the cost to activate its last ability. This will usually happen because you gained control of another player's Stalking Leonin or because a creature already on the battlefield became a copy of Stalking Leonin.")
        ruling("2017-08-25", "If you have multiple Stalking Leonins, you may choose a different opponent for each one. Be careful to keep track of which opponent is chosen for each Stalking Leonin.")
        ruling("2017-08-25", "There are several ways to secretly choose an opponent, including writing that player's name on a piece of paper that's kept with Stalking Leonin.")
        ruling("2017-08-25", "If Stalking Leonin leaves the battlefield and returns, it's considered a new object. You may choose a new opponent and you may activate its last ability again.")
        ruling("2017-08-25", "If a creature is attacking a planeswalker you control, it's not attacking you. Stalking Leonin's last ability can't target it.")
    }
}
