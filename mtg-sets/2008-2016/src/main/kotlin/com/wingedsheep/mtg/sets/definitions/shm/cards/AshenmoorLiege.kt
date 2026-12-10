package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ashenmoor Liege
 * {1}{B/R}{B/R}{B/R}
 * Creature — Elemental Knight
 * 4/1
 * Other black creatures you control get +1/+1.
 * Other red creatures you control get +1/+1.
 * Whenever this creature becomes the target of a spell or ability an opponent controls, that player
 * loses 4 life.
 *
 * "That player" is the controller of the targeting spell or ability — [Player.ControllerOfCause],
 * as on Thunderbreak Regent and Bonecrusher Giant.
 */
val AshenmoorLiege = card("Ashenmoor Liege") {
    manaCost = "{1}{B/R}{B/R}{B/R}"
    colorIdentity = "BR"
    typeLine = "Creature — Elemental Knight"
    power = 4
    toughness = 1
    oracleText = "Other black creatures you control get +1/+1.\n" +
        "Other red creatures you control get +1/+1.\n" +
        "Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "that player loses 4 life."

    // Other black creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.BLACK).youControl(),
                excludeSelf = true
            )
        )
    }

    // Other red creatures you control get +1/+1.
    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withColor(Color.RED).youControl(),
                excludeSelf = true
            )
        )
    }

    // Whenever this creature becomes the target of a spell or ability an opponent controls,
    // that player loses 4 life.
    triggeredAbility {
        trigger = Triggers.self.becomesTarget(byOpponent = true)
        effect = Effects.LoseLife(4, EffectTarget.PlayerRef(Player.ControllerOfCause))
        description = "Whenever this creature becomes the target of a spell or ability an opponent " +
            "controls, that player loses 4 life."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "181"
        artist = "Mark Zug"
        flavorText = "Cinders carry an ancestral grudge that makes them slow to trust and quick to retaliate."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a40793a-f5d1-4a1b-a7ab-0cb7513a00ca.jpg?1783942729"
        ruling("2008-05-01", "The abilities are separate and cumulative. If another creature you control is both of the listed colors, it will get a total of +2/+2.")
    }
}
