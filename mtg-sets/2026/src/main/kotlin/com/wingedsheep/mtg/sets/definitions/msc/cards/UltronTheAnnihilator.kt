package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UltronTheAnnihilator = card("Ultron the Annihilator") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Robot Villain"
    power = 3
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever Ultron enters or attacks, create a 2/2 colorless Robot Villain artifact creature token.\n" +
        "Whenever another artifact is put into your graveyard from the battlefield or an artifact card is " +
        "put into your graveyard from anywhere other than the battlefield, each opponent loses 1 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Robot", "Villain"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/9/5/957221ab-3614-446c-b436-f4f620d91a9c.jpg?1783902796"
        )
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Artifact.ownedByYou()).dies()
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.ownedByYou()).changesZone(to = Zone.GRAVEYARD, excludeFrom = Zone.BATTLEFIELD)
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "668"
        artist = "Eugene Maslovski"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/51879585-9cdf-499b-b7cc-226319c74a0c.jpg?1783903057"
    }
}
