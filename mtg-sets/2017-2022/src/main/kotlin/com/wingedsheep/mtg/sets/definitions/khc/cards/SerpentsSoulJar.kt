package com.wingedsheep.mtg.sets.definitions.khc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SerpentsSoulJar = card("Serpent's Soul-Jar") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact"
    oracleText = "Whenever an Elf you control dies, exile it.\n" +
        "{T}, Pay 2 life: Until end of turn, you may cast a creature spell from among cards exiled with " +
        "this artifact."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype(Subtype.ELF).youControl()).dies()
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD, linkToSource = true)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(2))
        effect = Effects.Pipeline {
            val exiled = gather(CardSource.FromLinkedExile())
            run(Effects.GrantMayPlayFromExile(
                from = exiled, nonLandOnly = true, castSpellTypes = setOf(CardType.CREATURE), maxPlays = 1,
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Dan Murayama Scott"
        flavorText = "The coils spiral like time itself, carrying spirits back around from death to reawakening."
        imageUri = "https://cards.scryfall.io/normal/front/0/8/08ae371f-ce62-475f-89a2-1f8a17cf950f.jpg?1783928336"
        ruling("2021-02-05", "Players can respond to the triggered ability that exiles the card from your graveyard by removing it in some other way. If the card leaves the graveyard before the ability of Serpent's Soul-Jar exiles it, Serpent's Soul-Jar won't let you cast it.")
        ruling("2021-02-05", "The activated ability doesn't change when you can cast the creature spell. In most cases, this means during your main phase while the stack is empty, although flash may change this.")
    }
}
