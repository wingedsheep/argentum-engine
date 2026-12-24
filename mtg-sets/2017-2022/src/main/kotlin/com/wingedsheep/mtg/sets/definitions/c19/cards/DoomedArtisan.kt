package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val DoomedArtisan = card("Doomed Artisan") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Artificer"
    power = 1
    toughness = 1
    oracleText = "Sculptures you control can't attack or block.\n" +
        "At the beginning of your end step, create a colorless Sculpture artifact creature token with " +
        "\"This token's power and toughness are each equal to the number of Sculptures you control.\""

    val sculptures = GameObjectFilter.Permanent.withSubtype("Sculpture")
    val size = DynamicAmounts.battlefield(Player.You, sculptures).count()

    staticAbility {
        ability = CantAttack(GroupFilter(sculptures.youControl()))
    }

    staticAbility {
        ability = CantBlock(GroupFilter(sculptures.youControl()))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.CreateToken(
            power = 0,
            toughness = 0,
            creatureTypes = setOf("Sculpture"),
            artifactToken = true,
            staticAbilities = listOf(SetBasePowerToughnessDynamicStatic(size, size)),
            imageUri = "https://cards.scryfall.io/normal/front/7/7/7711a586-37f9-4560-b25d-4fb339d9cd55.jpg?1783932825",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Victor Adame Minguez"
        flavorText = "\"Remember me not as I am, but as I should have been.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/e/ded9c409-7131-4b3f-a6b9-25fa32c5ec2c.jpg?1783932816"
        ruling("2019-08-23", "A Sculpture token will count itself, so it'll be at least 1/1.")
        ruling("2019-08-23", "Once Doomed Artisan has left the battlefield, your Sculptures can attack and block.")
        ruling("2019-08-23", "Sculpture is a creature type, not an artifact type.")
    }
}
