package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Steamflogger Boss — Future Sight #121
 * {3}{R} · Creature — Goblin Rigger · 3/3
 *
 * The lord half is two continuous statics over "other Rigger permanents you control".
 *
 * The second sentence (assembling two Contraptions instead of one) has no script: the engine has
 * no Contraption mechanic — no Contraption deck, sprockets, crank step, or assemble action — and no
 * card in the corpus can assemble a Contraption, so the replacement can never apply in any game this
 * engine can produce. The card therefore behaves exactly as printed in every reachable game.
 */
val SteamfloggerBoss = card("Steamflogger Boss") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Rigger"
    oracleText = "Other Riggers you control get +1/+0 and have haste.\n" +
        "If a Rigger you control would assemble a Contraption, it assembles two Contraptions instead."
    power = 3
    toughness = 3

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 0,
            filter = GroupFilter(
                GameObjectFilter.Permanent.withSubtype("Rigger").youControl(),
                excludeSelf = true,
            ),
        )
    }

    staticAbility {
        ability = GrantKeyword(
            Keyword.HASTE,
            GroupFilter(
                GameObjectFilter.Permanent.withSubtype("Rigger").youControl(),
                excludeSelf = true,
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Warren Mahy"
        flavorText = "\"Whip the Xs! Pinch the Os!\nWhat we're building, no one knows!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/0/007ce039-def1-4039-a0a0-ba72e8872dc5.jpg?1783943101"
    }
}
