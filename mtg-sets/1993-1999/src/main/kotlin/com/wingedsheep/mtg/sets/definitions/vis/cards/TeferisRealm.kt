package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TeferisRealm = card("Teferi's Realm") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "World Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player chooses artifact, creature, land, or " +
        "non-Aura enchantment. All nontoken permanents of that type phase out. (While they're phased out, " +
        "they're treated as though they don't exist. Each one phases in before its controller untaps " +
        "during their next untap step.)"

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        fun phaseOut(label: String, filter: GameObjectFilter) = EffectChoice(
            label,
            Effects.Pipeline {
                val permanents = gather(CardSource.BattlefieldMatching(filter.nontoken()))
                run(Effects.PhaseOutCollection(permanents))
            }
        )
        effect = Effects.ChooseAction(
            choices = listOf(
                phaseOut("Artifact", GameObjectFilter.Artifact),
                phaseOut("Creature", GameObjectFilter.Creature),
                phaseOut("Land", GameObjectFilter.Land),
                phaseOut("Non-Aura enchantment", GameObjectFilter.Enchantment.notSubtype(Subtype.AURA))
            ),
            player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Alan Rabinowitz"
        flavorText = "\"Fire is dead. Water has killed him.\"\n—From *The Stories of Nature*"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/aba3e4ea-2241-4f1e-a46b-70f512fe729e.jpg?1783946997"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
        ruling("2005-08-01", "Can affect itself if you choose \"non-Aura enchantment\".")
        ruling("2004-10-04", "Does not affect token permanents, only cards.")
    }
}
