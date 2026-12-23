package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ElderDruid = card("Elder Druid") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Cleric Druid"
    power = 2
    toughness = 2
    oracleText = "{3}{G}, {T}: You may tap or untap target artifact, creature, or land."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{G}"), Costs.Tap)
        val permanent = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.May(
            Effects.Modal(
                modes = listOf(
                    Mode.noTarget(Effects.Tap(permanent), "Tap that permanent"),
                    Mode.noTarget(Effects.Untap(permanent), "Untap that permanent")
                ),
                countsAsModalSpell = false
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "232"
        artist = "Richard Kane Ferguson"
        flavorText = "\"I am older than any Elder Druid before me, and still no child has been born with the Mark to take my place. When will the wheel turn?\"\n—Kolbjörn, Elder Druid of the Juniper Order"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/210f6fab-62f0-42ab-bd01-00d647bd25e7.jpg?1783947479"
        ruling("2004-10-04", "The decision of whether to tap or untap is made on resolution.")
    }
}
