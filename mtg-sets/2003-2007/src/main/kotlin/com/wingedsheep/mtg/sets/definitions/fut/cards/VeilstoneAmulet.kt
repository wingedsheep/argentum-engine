package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Veilstone Amulet
 * {3}
 * Artifact
 *
 * Whenever you cast a spell, creatures you control can't be the targets of spells or abilities
 * your opponents control this turn.
 *
 * The trigger's effect is a rule about the game, not an ability granted to the creatures, so it is
 * a [CardsInZonesCantBeTargeted] lock granted to the Amulet's controller for the turn (the Display
 * of Dominance shape): it also covers creatures that come under their control later that turn, and
 * it binds only spells and abilities the opponents control.
 */
val VeilstoneAmulet = card("Veilstone Amulet") {
    manaCost = "{3}"
    typeLine = "Artifact"
    oracleText = "Whenever you cast a spell, creatures you control can't be the targets of spells or " +
        "abilities your opponents control this turn."

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.GrantStaticAbility(
            CardsInZonesCantBeTargeted(
                zones = setOf(Zone.BATTLEFIELD),
                filter = GameObjectFilter.Creature.youControl(),
                sourceController = Player.EachOpponent
            ),
            EffectTarget.Controller
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166"
        artist = "Martina Pilcerova"
        flavorText = "Sometimes it's ostentatious to go unseen."
        imageUri = "https://cards.scryfall.io/normal/front/3/7/3705d3e4-317e-460d-b16e-e57238a19070.jpg?1783943090"
    }
}
