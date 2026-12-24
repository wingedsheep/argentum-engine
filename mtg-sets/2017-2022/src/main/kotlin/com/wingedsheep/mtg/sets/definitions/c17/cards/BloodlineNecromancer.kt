package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BloodlineNecromancer = card("Bloodline Necromancer") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Wizard"
    power = 3
    toughness = 2
    oracleText = "Lifelink\n" +
        "When this creature enters, you may return target Vampire or Wizard creature card from your " +
        "graveyard to the battlefield."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(
            GameObjectFilter.Creature.ownedByYou().withAnySubtype("Vampire", "Wizard"),
            zone = Zone.GRAVEYARD,
        ))
        effect = Effects.May(Effects.PutOntoBattlefieldFromGraveyard(t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Joe Slucher"
        flavorText = "\"The veil of death hides little from our kind.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42bffd03-3821-4b0f-9535-2eb455154587.jpg?1783935946"
    }
}
