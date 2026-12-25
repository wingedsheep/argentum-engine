package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StarfleetCommunicator = card("Starfleet Communicator") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Communicator Equipment"
    oracleText = "When you cast this spell, copy it. (The copy becomes a token.)\n" +
        "Equipped creature has \"Whenever this creature attacks, draw X cards, then you may put up to X " +
        "land cards from your hand onto the battlefield tapped, where X is the number of other creatures " +
        "you control with a Communicator attached to them.\"\n" +
        "Equip {1}"

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity)
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Effects.Pipeline {
                    val others = gather(
                        GameObjectFilter.Creature.youControl().hasAttached(GameObjectFilter.Any.withSubtype("Communicator")),
                        excludeSelf = true
                    )
                    run(Effects.DrawCards(others.count))
                    val lands = gather(Zone.HAND, filter = GameObjectFilter.Land)
                    val chosen = chooseUpTo(others.count, lands)
                    move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
                }
            ),
            filter = Filters.EquippedCreature
        )
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Wero Gallo"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac87fcef-019e-45d4-bc8a-0ccb3adaa3b5.jpg?1792507985"
        ruling("2026-10-07", "The value of X in the granted ability is calculated only once, as the ability resolves.")
    }
}
