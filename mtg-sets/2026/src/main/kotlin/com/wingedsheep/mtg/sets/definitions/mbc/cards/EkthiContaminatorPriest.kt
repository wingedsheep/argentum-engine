package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.TokenTemplateSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EkthiContaminatorPriest = card("Ekthi, Contaminator Priest") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Phyrexian Cleric"
    power = 3
    toughness = 3
    oracleText = "Other Phyrexians you control get +1/+1.\n" +
        "Each Equipment you control has living weapon. (Whenever an Equipment you control enters, create a " +
        "0/0 black Phyrexian Germ creature token, then attach that Equipment to it.)"

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Phyrexian"), excludeSelf = true))
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.enters(),
                effect = Effects.CreateToken(
                    power = 0, toughness = 0, count = 1,
                    creatureTypes = setOf("Phyrexian", "Germ"),
                    colors = setOf(Color.BLACK),
                    templateSource = TokenTemplateSource.NOT_PRINTED,
                ) then
                    Effects.AttachEquipment(CollectionSlot.CreatedTokens.asTarget)
            ),
            filter = GroupFilter(GameObjectFilter.Artifact.withSubtype("Equipment").youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Fariba Khamseh"
        flavorText = "\"Only through sacred infection can a vessel become pure.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/6/967e3120-a12b-4051-a8fc-98e9cdd987f8.jpg?1796744251"
    }
}
