package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DiabolicServitude = card("Diabolic Servitude") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, return target creature card from your graveyard to the battlefield.\n" +
        "When the creature put onto the battlefield with this enchantment dies, exile it and return this " +
        "enchantment to its owner's hand.\n" +
        "When this enchantment leaves the battlefield, exile the creature put onto the battlefield with " +
        "this enchantment."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Pipeline {
            val card = gather(CardSource.Entity(t))
            val returned = moveTracked(card, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.RecordSourceObjects(returned, "returned"))
        }
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).dies(recordedAs = "returned")
        effect = Effects.Exile(EffectTarget.TriggeringEntity) then Effects.ReturnToHand(EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.Pipeline {
            exile(gather(CardSource.SourceLinkedBattlefield("returned")))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cb1e0c9-9041-44cd-9e96-87cf14c67068.jpg?1783946346"
        ruling("2004-10-04", "If the creature is on the battlefield and is returned to its owner’s hand or is exiled, this card loses track of the creature and has no further effects in the future.")
    }
}
