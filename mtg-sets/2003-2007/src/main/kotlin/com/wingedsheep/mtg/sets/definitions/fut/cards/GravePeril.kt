package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Grave Peril
 * {1}{B}
 * Enchantment
 * When a nonblack creature enters, sacrifice this enchantment. If you do, destroy that creature.
 *
 * Any nonblack creature, under any player's control. The sacrifice happens on resolution (it is
 * not optional — ruling) and gates the destroy through [Effects.IfYouDo]: when several triggers
 * are on the stack, only the first to resolve finds Grave Peril to sacrifice, so only that one
 * destroys its creature; if Grave Peril has already left the battlefield, nothing is destroyed.
 * "That creature" is the triggering entity.
 */
val GravePeril = card("Grave Peril") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When a nonblack creature enters, sacrifice this enchantment. If you do, destroy that creature."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.notColor(Color.BLACK)).enters()
        effect = Effects.IfYouDo(
            action = SacrificeSelfEffect,
            then = Effects.Destroy(EffectTarget.TriggeringEntity),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
            descriptionOverride = "Sacrifice this enchantment. If you do, destroy that creature.",
        )
        description = "When a nonblack creature enters, sacrifice this enchantment. If you do, destroy that creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Daarken"
        flavorText = "\"Sometimes the grave does not wait for death before relishing its feast of flesh and bones.\"\n—Ezrith, druid of the Dark Hours"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1d301f6-1ae2-4e26-a736-e59c7a8f2198.jpg?1783943115"
        ruling("2007-05-01", "This ability is not optional.")
        ruling("2007-05-01", "If multiple nonblack creatures enter at the same time, Grave Peril will destroy only one of them. Grave Peril's ability will trigger multiple times, but only the first one to resolve will do anything.")
        ruling("2007-05-01", "If a nonblack creature enters and Grave Peril triggers, then another nonblack creature enters, Grave Peril will trigger again and destroy only the last creature to enter.")
    }
}
