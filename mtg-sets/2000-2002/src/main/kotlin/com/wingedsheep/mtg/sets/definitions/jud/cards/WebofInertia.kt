package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WebofInertia = card("Web of Inertia") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of combat on each opponent's turn, that player may exile a card from their graveyard. If the player doesn't, creatures they control can't attack you this turn."

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.PayOrSuffer(
            player = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            cost = Costs.pay.Exile(zone = Zone.GRAVEYARD),
            consequenceDescription = "your creatures can't attack Web of Inertia's controller this turn",
            suffer = Effects.GrantStaticAbility(
                ability = CantAttackYou(GroupFilter(GameObjectFilter.Creature.controlledByTriggeringPlayer())),
                target = EffectTarget.Controller,
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e6d2721-1dfc-4f4f-a914-9352ca6981c0.jpg"
        ruling("2014-02-01", "Web of Inertia still allows creatures to attack planeswalkers you control.")
    }
}
