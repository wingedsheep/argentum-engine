package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val EyeOfDoom = card("Eye of Doom") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters, each player chooses a nonland permanent and puts a doom counter on it.\n" +
        "{2}, {T}, Sacrifice this artifact: Destroy each permanent with a doom counter on it."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                val permanents = gather(GroupFilter.AllNonlandPermanents)
                chooseExactly(1, permanents, prompt = "Choose a nonland permanent for a doom counter")
            }
            run(Effects.AddCountersToCollection(chosen, CounterType.DOOM))
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Patterns.Group.destroyAll(GroupFilter(GameObjectFilter.Permanent.withCounter(CounterType.DOOM)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "243"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b48d431d-3ead-417e-8f2a-0189bd1ef9f3.jpg?1783939638"
        ruling("2013-10-17", "The active player chooses a permanent first, followed by each other player in turn order. Each player will know what previous players have chosen when making their own choice. Then the doom counters are put on all the chosen permanents simultaneously.")
        ruling("2013-10-17", "None of the permanents are targeted. A player can choose a permanent with protection from artifacts, for example.")
        ruling("2013-10-17", "If a permanent with a doom counter isn’t destroyed by Eye of Doom’s last ability (perhaps because it has indestructible or it regenerated), the doom counter will remain on that permanent.")
    }
}
