package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CybermanPatrol = card("Cyberman Patrol") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Cyberman"
    power = 2
    toughness = 2
    oracleText = "Artifact creatures you control have afflict 3. (Whenever a creature with afflict 3 becomes " +
        "blocked, defending player loses 3 life.)"

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.becomesBlocked(),
                effect = Effects.LoseLife(3, EffectTarget.PlayerRef(Player.DefendingPlayer))
            ),
            filter = GroupFilter(GameObjectFilter.ArtifactCreature.youControl())
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "174"
        artist = "Anton Solovianchyk"
        flavorText = "\"Obey or you will be destroyed.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/6/566ae475-48cd-42d0-8d96-168529b2180d.jpg?1783914617"
    }
}
