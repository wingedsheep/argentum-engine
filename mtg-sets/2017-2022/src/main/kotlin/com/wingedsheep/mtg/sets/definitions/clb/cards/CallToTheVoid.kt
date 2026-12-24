package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.references.Player

val CallToTheVoid = card("Call to the Void") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player secretly chooses a creature they control and a creature they don't control. Then " +
        "those choices are revealed. Destroy each creature chosen this way."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            val own = collectFrom(Player.Each) { chooseExactly(1, gather(GameObjectFilter.Creature.youControl()), useTargetingUI = true) }
            val others = collectFrom(Player.Each) {
                chooseExactly(1, gather(GameObjectFilter.Creature.youDontControl()), useTargetingUI = true)
            }
            move(own, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            move(exclude(others, own), CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Liiga Smilshkalne"
        flavorText = "Bhaal's mortal children carried within them a darkness that, left unchecked, would devour them all."
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6836cfea-c203-49f4-b8d1-f1e8aa790db5.jpg?1783922765"
        ruling("2022-06-10", "If a creature is chosen more than once, it is destroyed only once. For example, having a single shield counter on it would allow it to survive.")
        ruling("2022-06-10", "For each player to secretly choose the creatures, that player should write down their choices without showing them to anyone else. Each player then keeps their choices secret until all players simultaneously reveal their choices.")
    }
}
