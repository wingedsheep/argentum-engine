package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NeurokTransmuter = card("Neurok Transmuter") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "{U}: Target creature becomes an artifact in addition to its other types until end of turn.\n" +
        "{U}: Until end of turn, target artifact creature becomes blue and isn't an artifact."

    activatedAbility {
        cost = Costs.Mana("{U}")
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCardType("ARTIFACT", t, Duration.EndOfTurn)
        description = "{U}: Target creature becomes an artifact in addition to its other types until end of turn."
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        val t = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.ChangeColor(t, setOf(Color.BLUE)) then
            Effects.GrantStaticAbility(
                ability = RemoveCardType("ARTIFACT", GroupFilter.source()),
                target = t,
                gainsAbility = false
            )
        description = "{U}: Until end of turn, target artifact creature becomes blue and isn't an artifact."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "27"
        artist = "Mark Zug"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e604172f-e9b8-41bc-aee4-691f9fa4ce42.jpg?1783944448"
        ruling("2004-12-01", "Neurok Transmuter’s second ability removes the type “artifact” — and any artifact subtypes — from the artifact creature it targets. It doesn’t remove any other types or any subtypes of other types, and it doesn’t remove supertypes. If the artifact was legendary, it’s still legendary, and the “Legend rule” applies normally.")
        ruling("2004-12-01", "Equipment that stops being an artifact loses the subtype “Equipment.” Permanents without the subtype Equipment can’t equip creatures. Of course, artifact creatures can’t equip anything either.")
        ruling("2004-12-01", "Neurok Transmuter’s second ability interacts strangely with March of the Machines from the Mirrodin set. If an artifact is an artifact creature only because March of the Machines is on the battlefield and you then activate Neurok Transmuter’s second ability on that artifact creature, the result is a permanent with no types whatsoever. Neurok Transmuter’s ability removes the type “artifact.” March of the Machines depends on knowing what is and isn’t an artifact. The permanent won’t be an artifact when March of the Machine’s effect is applied and therefore it won’t be turned into a creature.")
    }
}
