package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val LocutusOfBorg = card("Locutus of Borg") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Artifact Creature — Borg"
    power = 3
    toughness = 3
    oracleText = "Lifelink\n" +
        "Artifact creatures you control have \"Whenever this creature deals combat damage to a player, " +
        "create a 1/1 colorless Borg artifact creature token.\""

    keywords(Keyword.LIFELINK)

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                effect = Effects.CreateToken(
                    power = 1, toughness = 1, count = 1,
                    creatureTypes = setOf("Borg"),
                    artifactToken = true,
                    imageUri = "https://cards.scryfall.io/normal/front/6/6/662d060a-719c-42bf-8bee-cf602a045ff0.jpg?1793364924"
                )
            ),
            filter = GroupFilter(GameObjectFilter.ArtifactCreature.youControl())
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "97"
        artist = "Anton Solovianchyk"
        flavorText = "\"Why do you resist? We only wish to raise quality of life for all species.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b2e5971-d31c-4f6d-9bee-4b13a402e798.jpg?1794300032"
    }
}
