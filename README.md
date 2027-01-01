<div align="center">

# EasyMeto

**A local workspace for benchmarking optimization algorithms and running feature selection experiments.**

![Version](https://img.shields.io/badge/version-0.5.0-2563EB)
![Python](https://img.shields.io/badge/Python-3.11-3776AB?logo=python&logoColor=white)
![React](https://img.shields.io/badge/React-TypeScript-20232A?logo=react)
![SQLite](https://img.shields.io/badge/storage-SQLite-003B57?logo=sqlite)
![CUDA](https://img.shields.io/badge/CUDA-optional-76B900?logo=nvidia&logoColor=white)

[Installation](#installation) · [Quick start](#quick-start) · [Datasets](#datasets) · [Optimizer plugins](#optimizer-plugins) · [Transfer plugins](#transfer-plugins) · [Development](#development)

</div>

EasyMeto lets you write an optimizer in Python, compare it with other algorithms under the same evaluation budget, and inspect the results in a browser. The experiment engine schedules independent runs, tracks the best solution, and saves results locally. You do not need to write a user interface, a database adapter, or a reporting pipeline for each algorithm.

The same optimizer can solve continuous benchmark problems and select features for a classifier. In feature selection, a transfer function converts each continuous candidate into a binary feature mask before the engine evaluates it.

> **Scope of v0.5.0:** Single-objective minimization over continuous vectors with scalar lower and upper bounds shared by all coordinates. The browser interface connects to a local Python server. The Tauri directory is inactive scaffolding, not the application entry point.

## Contents

- [Features and architecture](#features-and-architecture)
- [Installation](#installation) and [optional CUDA support](#optional-cuda-support)
- [Quick start](#quick-start) and [parallel execution](#parallel-execution)
- [Benchmark suites](#benchmark-suites)
- [Datasets](#datasets) and [feature selection](#feature-selection)
- [Optimizer plugins](#optimizer-plugins)
- [Transfer plugins](#transfer-plugins)
- [Analysis and exports](#analysis-and-exports)
- [Database and backups](#database-and-backups)
- [Development](#development) and [contributing](#contributing)
- [Troubleshooting](#troubleshooting)
- [Reproducibility](#reproducibility), [references](#references), and [license](#license)

## Features and architecture

| Area | What you can do |
|---|---|
| Experiment design | Search and sort algorithms, edit parameters, select multiple functions, and set budgets, repetitions, and seeds. |
| Optimizers | Start with Particle Swarm Optimization (PSO) and Random Search, or add a Python plugin. |
| Benchmarks | Compare algorithms on 13 classical functions and three CEC suites. |
| Feature selection | Configure classifiers, transfer functions, hold-out validation, or nested cross-validation. |
| Library | Inspect formulas, reference plots, and dataset metadata. |
| History | Reopen saved experiments and inspect individual runs. |
| Analysis & charts | Compare ranks and convergence, customize chart labels, and export figures and tables. |
| Settings | Adjust the theme, color palette, and chart preferences. |

```mermaid
flowchart TD
    UI[React and TypeScript] <--> API[preview.py]
    API <--> Store[store.py]
    Store <--> DB[(experiments.sqlite3)]
    Store --> Worker[science/worker.py]
    Worker --> Plugin[Optimizer plugin]
    Plugin --> Eval[problem.evaluate]
    Eval --> Bench[Classical or CEC objective]
    Eval --> Transfer[Transfer function]
    Transfer --> Mask[Binary feature mask]
    Mask --> Model[Classifier and validation]
    Data[(MAT datasets)] --> Model
```

The optimizer only needs to propose candidates and call `problem.evaluate(vector)`. The engine handles objective dispatch, evaluation counting, best-so-far tracking, and persistence.

## Installation

### Requirements

| Dependency | When you need it |
|---|---|
| [Python 3.11](https://www.python.org/downloads/), 64-bit | Local server and experiment engine |
| A modern browser | User interface |
| Internet access | Initial dependency installation and updates |
| [Node.js](https://nodejs.org/) 22.12+ and npm | Only when changing the frontend or building a missing `dist/` directory |
| [PyTorch](https://pytorch.org/get-started/locally/) with CUDA support | Optional NVIDIA GPU acceleration for KNN |

A release containing `dist/index.html` does not require Node.js, Rust, MATLAB, or a separate database server to run. Python dependencies are listed in [`requirements.txt`](requirements.txt).

### Windows — recommended setup

1. Install Python 3.11 and enable **Add Python to PATH**.
2. Extract the complete project into a writable directory such as `C:\Projects\EasyMeto`. Do not run the launcher from inside the ZIP archive.
3. Run [`Start-Windows.bat`](Start-Windows.bat). On first launch, it creates `.venv`, installs the dependencies, and starts the local server.
4. If the browser does not open automatically, visit the URL printed in the terminal.
5. Keep the terminal open while experiments are running. When the runs finish, press `Ctrl+C` in the terminal to stop the server.

> Run only one server instance per project directory. Closing the browser tab does not necessarily stop the server.

<details>
<summary><strong>Manual installation on Windows using PowerShell</strong></summary>

Run these commands from the directory containing `preview.py`:

```powershell
py -3.11 -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -c "import scipy, opfunu, pkg_resources; print('Ready')"
.\.venv\Scripts\python.exe preview.py
```

Calling the virtual environment's Python executable directly avoids changing the PowerShell execution policy.

</details>

<details>
<summary><strong>Manual installation on Linux and macOS</strong></summary>

```bash
python3.11 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
python -c "import scipy, opfunu, pkg_resources; print('Ready')"
python preview.py
```

If your Linux distribution packages `venv` separately, install the package matching your Python version first. For subsequent launches, activate the environment and run `python preview.py`.

</details>

### Optional CUDA support

Complete the CPU installation first, then stop EasyMeto. Use the [official PyTorch installation selector](https://pytorch.org/get-started/locally/) to obtain the command appropriate for your operating system and NVIDIA driver. Install PyTorch into the same `.venv` that runs EasyMeto. On Windows, replace the command's `pip` or `pip3` prefix with `.\.venv\Scripts\python.exe -m pip`.

Check that the application environment can access CUDA:

```powershell
.\.venv\Scripts\python.exe -c "import torch; print(torch.__version__); print(torch.cuda.is_available())"
```

If the last line is `True`, restart EasyMeto, select **KNN**, choose **GPU · CUDA**, and use one worker. Select **CPU** explicitly if CUDA is unavailable or you use another classifier.

CUDA accelerates KNN computations, not the entire optimizer. Data transfer overhead can make GPU execution slower on small datasets. Floating-point precision and distance ties can also produce differences between CPU and GPU results.

### Applying a release patch

A patch is not a standalone installation. Check the required base version, stop the server, and [back up your data](#database-and-backups). Merge the contents of the patch's `EasyMeto/` directory into the existing project root. Do not delete the existing directory first. If the patch includes a prebuilt `dist/`, no frontend rebuild is necessary. Restart the application and use `Ctrl+F5` to refresh cached assets.

## Quick start

### Compare PSO with Random Search

Use this small CPU experiment to check your installation. It is a smoke test, not evidence that one optimizer outperforms another.

| Setting | Example value |
|---|---|
| Experiment name | `classical-demo-01` |
| Suite | `Classical` |
| Functions | `Sphere`, `Rastrigin` |
| Algorithms | `PSO`, `Random Search` with default parameters |
| Dimension | `10` |
| Evaluation budget | `500` |
| Runs | `3` |
| Workers | `2` |
| Parallel mode | `By run` |
| Seed | `42` |

1. Enter a unique experiment name and select the suite and functions.
2. Search for each algorithm by name or ID. Click a selected algorithm to inspect its parameters.
3. Set the evaluation budget, repetitions, workers, and seed. Click **Run experiment**.
4. Open the saved experiment in **History**. In **Analysis & charts**, switch between the two functions and inspect the table and convergence curves.

This configuration schedules `2 functions × 2 algorithms × 3 runs = 12 runs`. If all runs finish, the engine performs `12 × 500 = 6,000` objective evaluations. **The budget counts evaluations, not generations.** Evaluating the initial population consumes part of that budget.

### Parallel execution

- **By run** distributes independent runs across workers. This is useful when testing one algorithm with many repetitions.
- **By algorithm** groups work by optimizer. Workers may finish at different times if the optimizers have different runtimes.
- **Within a run**, call `problem.evaluate()` sequentially. Do not create a thread or process pool for objective evaluations inside a plugin.

Start with a short timing run before launching a large experiment. In nested cross-validation, one mask evaluation can require several classifier fits.

## Benchmark suites

| Suite | Engine identifiers | Supported dimensions |
|---|---|---|
| Classical | Function names | 1–100; Rosenbrock requires at least 2 |
| CEC 2017 | `2017-F1` through `2017-F29` | 10, 30, 50, 100 |
| CEC 2019 | `2019-F1` through `2019-F10` | F1: 9; F2: 16; F3: 18; F4–F10: 10 |
| CEC 2022 | `F1` through `F12` | 10, 20 |

<details>
<summary><strong>Default search domains for the 13 classical functions</strong></summary>

| Function | Lower bound | Upper bound |
|---|---:|---:|
| Sphere | -100 | 100 |
| Rastrigin | -5.12 | 5.12 |
| Ackley | -32.768 | 32.768 |
| Griewank | -600 | 600 |
| Rosenbrock | -30 | 30 |
| Schwefel 2.26 | -500 | 500 |
| Schwefel 2.22 | -10 | 10 |
| Schwefel 1.2 | -100 | 100 |
| Schwefel 2.21 | -100 | 100 |
| Step | -100 | 100 |
| Zakharov | -5 | 10 |
| Levy | -10 | 10 |
| Sum squares | -10 | 10 |

</details>

Enable **Use custom LB / UB** to set shared bounds for all coordinates. The lower bound must be strictly less than the upper bound. Select **Restore benchmark bounds** to return to the standard domain. Changing the bounds can exclude the known optimum, so document any overrides in your report.

A surface plot in **Library** is a two-dimensional slice. For higher-dimensional CEC functions, the remaining coordinates are fixed at zero. The lowest point visible in the plot is not necessarily the global minimum.

> [!NOTE]
> EasyMeto uses `opfunu==1.0.4` for CEC objectives. The identifiers and dimensions above describe [this release's registry](science/benchmarks.py). Before publishing results, check function numbering, shift and rotation data, optimum values, budgets, and evaluation rules against the original competition specification. Successful execution does not establish equivalence to the official implementation.

## Datasets

A **dataset** is an input file for a feature selection experiment. The **SQLite database** stores application records. To add research data, import a `.mat` file through the interface. You do not need to create a SQL table or edit `experiments.sqlite3`.

### Input format

| Property | Requirement |
|---|---|
| File format | MATLAB MAT v4–7.2; HDF5-based v7.3 is not supported |
| Variable names | `X` and `Y`, `X` and `y`, or `feat` and `label` |
| Features | Dense numeric matrix of shape `(n_samples, n_features)` |
| Labels | Numeric row or column vector with one label per sample |
| Classes | 2–256 classes, with at least 3 samples per class |
| Values | Finite numbers only; no strings, sparse matrices, `NaN`, or infinity |

Each **row** represents a sample and each **column** represents a feature. Exclude the target, record IDs, and any columns that reveal the outcome from `X`. Passing the import checks does not guarantee there are enough training examples for every choice of fold count or KNN neighborhood size.

### Import through the interface

1. Set **Problem type** to **Feature selection**.
2. Choose a trusted `.mat` file. To try the workflow, use [`examples/Signal24.mat`](examples/Signal24.mat), a synthetic dataset with 180 samples, 24 features, and two classes.
3. Compare the displayed sample, feature, and class counts with your source data. Inspect the dataset metadata in **Library**.
4. Select the registered dataset from the list for subsequent experiments. Copying a file directly into `datasets/` does not replace the import and registration process.

### Create a MAT file in Python

This example uses dependencies included in the project and produces an importable `iris.mat` file:

```python
from scipy.io import savemat
from sklearn.datasets import load_iris

X, y = load_iris(return_X_y=True)
assert X.shape[0] == y.size
savemat('iris.mat', {'X': X, 'Y': y.reshape(-1, 1)}, format='5')
print(X.shape, y.shape)  # (150, 4) (150,)
```

### Convert a numeric CSV file to MAT

Direct CSV import is not supported. The following example assumes `samples.csv` has one header row, a numeric class label in the final column, and numeric features in all other columns. It does not require pandas.

```python
import numpy as np
from scipy.io import savemat

rows = np.loadtxt('samples.csv', delimiter=',', skiprows=1, ndmin=2)
if rows.shape[1] < 2 or not np.isfinite(rows).all():
    raise ValueError('Expected finite features and a numeric label column')

X, Y = rows[:, :-1], rows[:, -1:]
classes, counts = np.unique(Y, return_counts=True)
if not 2 <= classes.size <= 256 or counts.min() < 3:
    raise ValueError('Check class counts')

savemat('samples.mat', {'X': X, 'Y': Y}, do_compression=True)
print('Samples:', X.shape[0], 'Features:', X.shape[1])
print('Class counts:', dict(zip(classes, counts)))
```

Remove `skiprows=1` for a file without a header. If labels are strings, encode them as numbers first and keep a separate mapping from codes to class names.

### Save a compatible file in MATLAB

```matlab
% X: samples by features; Y: one numeric label per sample
Y = Y(:);
assert(size(X, 1) == numel(Y));
assert(all(isfinite(X(:))) && all(isfinite(Y)));
save('my_dataset.mat', 'X', 'Y', '-v7');
```

### Validate a file before importing it

Run the application's own decoder from the project root using the project environment:

```python
from pathlib import Path
from science.features import decode

X, y, labels = decode(Path('my_dataset.mat').read_bytes())
print('Shape:', X.shape, 'Labels:', labels, 'Samples:', y.size)
```

This checks the file without registering it in the Library. Only open files from trusted sources.

## Feature selection

Each optimizer coordinate corresponds to one feature. The transfer function converts the continuous vector into a binary mask, where `1` includes the feature. If the resulting mask is empty, the engine randomly enables one feature. Feature indices in reports start at **1**.

### Run a sample experiment

Choose `Signal24.mat`, transfer function `S1`, bounds `[-1, 1]`, KNN with five neighbors, `alpha=0.99`, a budget of 50 evaluations, three repetitions, and `seed=42`. Open **Classifier** and **Split** to review the configuration, then click **Save settings** before launching the experiment.

### Objective function

$$
J(m)=\alpha\left(1-A_{\mathrm{search}}(m)\right)+(1-\alpha)\frac{\lVert m\rVert_0}{d}
$$

- $m$ is the binary mask and $d$ is the total number of features.
- $A_{\mathrm{search}}$ is the accuracy used during optimization, expressed as a fraction between zero and one.
- $\lVert m\rVert_0$ counts selected features.
- Increasing $\alpha$ places more weight on classification error relative to subset size. The optimizer **minimizes** $J$.

For example, with search accuracy `0.90`, 6 selected features out of 24, and `alpha=0.99`, the cost is `0.99 × 0.10 + 0.01 × 0.25 = 0.1015`. This value is neither test accuracy nor the test error percentage.

### Classifiers and validation

Available classifiers are **KNN**, **SVM**, **Decision Tree**, **Random Forest**, **Extra Trees**, **Logistic Regression**, and **Gaussian Naive Bayes**. The models receive raw input features. The SVM option `gamma=scale` sets the kernel coefficient; it does not standardize the input columns.

| Method | Score used during search | Final evaluation |
|---|---|---|
| Hold-out | Accuracy on the training data used to fit the model | Reserved test set; 20% by default |
| Nested cross-validation | Mean inner-validation accuracy | Outer test fold; defaults to 5 outer and 3 inner folds |

> [!IMPORTANT]
> Hold-out search scores can be optimistic, especially for KNN, because a training sample can be its own neighbor. Consider nested cross-validation for research comparisons. Do not use test results to tune optimizer or classifier parameters.

Algorithms share the split determined by the seed and repetition number. Hold-out attempts a stratified split first and falls back to a simple random split when stratification is infeasible. In nested cross-validation, every outer fold receives an independent search with the full budget. Three repetitions and five outer folds therefore produce **15 searches per algorithm and configuration**, not three.

Fit any data-dependent preprocessing only on the training portion of each split. Scaling or selecting features on the entire dataset before splitting can leak test information into training.

## Optimizer plugins

> [!WARNING]
> Plugins execute Python code with your user permissions and without a sandbox. Review the entire source before placing a plugin in a discovery directory. Even loading a transfer plugin for inspection can execute its top-level code.

An optimizer plugin consists of two files. The following example implements a single-solution Gaussian local search with occasional random restarts. It illustrates the interface; it is not a verified implementation of a published algorithm.

```text
science/algorithms/
├── pso/
├── random_search/
└── gaussian_walk/
    ├── manifest.json
    └── algorithm.py
```

### 1. Define metadata and parameters

**`science/algorithms/gaussian_walk/manifest.json`**

```json
{
  "id": "gaussian_walk",
  "name": "Gaussian Walk",
  "version": "1.0.0",
  "domain": "continuous",
  "parameters": {
    "sigma": [0.10, 0.01, 1.00, 0.01],
    "restart": [0.05, 0.00, 1.00, 0.01]
  }
}
```

Each parameter uses `[default, minimum, maximum, step]`. Here, `sigma` is a fraction of the search domain's width. With `sigma=0.10` and bounds `[-5, 5]`, the Gaussian step has a standard deviation of `1`.

- Use a unique ID matching `[a-z][a-z0-9_]{0,47}`. The ID `constructor` is reserved.
- Supply a nonempty `name` and `version`. Set `domain` to `continuous`, including for optimizers intended for feature selection.
- Use finite numeric parameter values and a positive step. Defaults and chosen values must fall within the bounds and lie on the grid `minimum + k × step`.
- Use `"parameters": {}` if there are no configurable parameters. JSON does not support comments or trailing commas.

### 2. Implement the optimizer

**`science/algorithms/gaussian_walk/algorithm.py`**

```python
def optimize(problem, params, rng):
    """Greedy Gaussian search with occasional random restarts."""
    lo, hi = problem.low, problem.high
    dim = problem.dimension
    scale = params['sigma'] * (hi - lo)

    def sample():
        return [rng.uniform(lo, hi) for _ in range(dim)]

    # Keep a stable identity for stateful binary mappings.
    objective = getattr(problem, 'objective', None)
    if hasattr(objective, 'agent'):
        objective.agent = 0

    current = sample()
    score = problem.evaluate(current)

    while problem.remaining:
        restart = rng.random() < params['restart']
        if restart:
            candidate = sample()
        else:
            candidate = [
                min(hi, max(lo, value + rng.gauss(0.0, scale)))
                for value in current
            ]

        cost = problem.evaluate(candidate)
        if restart or cost < score:
            current, score = candidate, cost
```

A restart may replace the current solution with a worse one. The engine tracks the best solution independently, so the best result found earlier is preserved.

### 3. Follow the optimizer contract

The worker calls `optimize(problem, params, rng)` once per run.

| Member | Meaning |
|---|---|
| `problem.dimension` | Required length of each candidate vector |
| `problem.low`, `problem.high` | Inclusive scalar bounds for every coordinate |
| `problem.budget` | Total objective evaluations allowed |
| `problem.remaining` | Evaluations still available |
| `problem.evaluate(x)` | Returns the cost, consumes one evaluation, and updates the best solution |
| `params` | Validated parameter dictionary for this run |
| `rng` | A `random.Random` instance seeded by the engine |

The worker does not use the return value of `optimize` as the result. Consume the budget exactly, never call the underlying objective directly, and use the supplied `rng` rather than a global random generator. Send debugging output to `stderr`; the worker uses `stdout` for JSON communication.

For population-based optimizers, the budget can end partway through a generation. Check it before each evaluation. If a transfer function uses previous masks, keep a stable identifier for every agent:

```python
for agent_id, vector in population:
    if not problem.remaining:
        return
    objective = getattr(problem, 'objective', None)
    if hasattr(objective, 'agent'):
        objective.agent = agent_id
    fitness = problem.evaluate(vector)
    # Update this agent's state here.
```

This snippet assumes `population` contains `(agent_id, vector)` pairs. When sorting the population, move the ID with its agent. A row number after sorting is not a stable identity. See the [built-in PSO implementation](science/algorithms/pso/algorithm.py) for a complete population-based example.

### 4. Test the plugin independently

After saving both files, run this code from the project root in the application environment:

```python
import math
import random
import runpy
from science.worker import CATALOG, WARNINGS, Problem, check_params

assert 'gaussian_walk' in CATALOG, WARNINGS
meta, source = CATALOG['gaussian_walk']
params = {key: rule[0] for key, rule in meta['parameters'].items()}
check_params(meta['id'], params)
optimize = runpy.run_path(str(source))['optimize']


def trial():
    p = Problem('Sphere', dimension=5, budget=37)
    optimize(p, params.copy(), random.Random(42))
    assert p.remaining == 0 and p.count == 37
    assert math.isfinite(p.best) and p.best >= 0
    assert all(p.low <= value <= p.high for value in p.position)
    return p.best, p.trace


assert trial() == trial(), 'Check random number generation'
print('Gaussian Walk: OK')
```

This checks discovery, budget consumption, and repeatability on a simple objective. It does not establish scientific correctness or convergence quality. Restart the server and search for **Gaussian Walk**. Python-only plugin changes do not require a frontend rebuild.

### 5. Document provenance and verification status

Use the [PSO manifest](science/algorithms/pso/manifest.json) as a template for publication metadata. A paper title and publication year are references, not proof that the implementation matches the paper.

To mark an implementation as verified, the worker requires `paper` metadata and a matching pair of `approvalUrl` and the SHA-256 digest of `algorithm.py` in the maintainer-reviewed `APPROVALS` set. The approval set is empty in this release. Setting `verified` in a plugin manifest does not bypass this check.

## Transfer plugins

A transfer function's **name** identifies the curve or rule. Its **mapping mode** determines how the output becomes a binary feature mask. For example, `V2` identifies a curve, while `flip` describes how it updates the previous bit.

| Mode | Behavior for probability `p` |
|---|---|
| `threshold` | Set the new bit to 1 with probability `p`, independently of the previous bit. |
| `flip` | Invert the previous bit with probability `p`. |
| `cross` | Set the new bit to 1 with probability `p` if the previous bit was 0, or `1-p` if it was 1. |

When no previous mask is available, the current implementation initializes `flip` and `cross` from `x > 0.5`. See the [transfer registry](science/transfer_functions.py) for `S1–S4`, `V1–V4`, `X1–X4`, `U`, `X`, and `Z`. The bundled [`power_u.py`](science/transfers/power_u.py) shows how to implement a parameterized transfer.

### `THRESHOLD` versus `threshold`

`THRESHOLD` is a **deterministic function ID**, not the probabilistic `threshold` mapping mode. It compares each coordinate with the midpoint of the active bounds:

$$
m_i = \begin{cases}
1 & x_i > (LB+UB)/2 \\
0 & x_i \leq (LB+UB)/2
\end{cases}
$$

With `LB=2` and `UB=8`, the midpoint is `5`. The input `[2, 5, 8]` maps to `[0, 0, 1]`. A value exactly at the midpoint maps to zero. The feature selection engine applies its empty-mask fallback afterward.

### 1. Create a transfer plugin

Create **`science/transfers/softsign_custom.py`**. Transfer plugins do not need a manifest. This example maps negative inputs to lower probabilities and positive inputs to higher probabilities:

```python
import numpy as np


class SoftsignCustom(Transfer):
    id = 'SOFTSIGN_CUSTOM'
    family = 'Custom'
    version = '1.0.0'
    mode = 'threshold'
    formula = 'T(x) = 0.5 * (1 + x / (a + |x|))'
    parameters = {'a': [1.0, 0.1, 10.0, 0.1]}

    def probability(self, x, **params):
        a = params['a']
        return 0.5 * (1.0 + x / (a + np.abs(x)))
```

The loader injects the `Transfer` base class into the plugin's namespace. The file is not intended to run directly with `python softsign_custom.py`.

### 2. Follow the registration rules

- Place the `.py` file directly in `science/transfers/`. Filenames starting with `_` are skipped.
- Define exactly one `Transfer` subclass per file. Use a unique ID matching `[A-Z][A-Z0-9_]{0,39}` and avoid the aliases `S` and `V`.
- Provide a nonempty `formula` string and one of the three supported mapping modes.
- Use `[default, minimum, maximum, step]` for parameter definitions, or `parameters = {}` if no parameters are needed.
- Return a NumPy-compatible array with the same shape as `x` and finite values in `[0, 1]`. Do not sample random bits inside `probability`; the engine handles sampling.
- Registration tests the default curve at 121 points over `[-6, 6]`. Also test your actual search bounds and parameter extremes.

### 3. Test the curve and midpoint rule

```python
import numpy as np
from science.transfer_functions import (
    REGISTRY, WARNINGS, apply_transfer_function,
)

assert 'SOFTSIGN_CUSTOM' in REGISTRY, WARNINGS
t = REGISTRY['SOFTSIGN_CUSTOM']
x = np.array([-1.0, 0.0, 1.0])
p = t.values(x, t.settings({'a': 1.0}))
np.testing.assert_allclose(p, [0.25, 0.50, 0.75])

mask = apply_transfer_function(
    np.array([2.0, 5.0, 8.0]), 'THRESHOLD', bounds=(2, 8)
)
np.testing.assert_array_equal(mask, [0, 0, 1])
print('Transfer checks: OK')
```

Restart the server, inspect the formula and curve in **Library**, and run a small experiment on the sample dataset. If the plugin is missing, inspect the registry warnings and file location.

## Analysis and exports

Open a completed experiment in **Analysis & charts**. Before comparing results, confirm the function or dataset, dimensions, evaluation budget, split method, and repetition count.

| Metric | Interpretation |
|---|---|
| `Avg` | Mean of the best final costs across runs. Lower is better. |
| `Std` | Sample standard deviation. Undefined for a single observation. |
| `Average rank` | Mean rank across selected functions. Lower is better; tied entries receive the average of the ranks they occupy. |
| `Convergence` | Mean best-so-far cost at sampled evaluation counts, not generation numbers. |
| `Gain` | Test accuracy with selected features minus test accuracy with all features, in percentage points. |

Benchmarks report the **raw objective value**, not the error relative to the known optimum. In feature selection, `Avg` and `Std` in the main table describe **cost**, not test accuracy. An accuracy increase from 80% to 83% is a gain of 3 percentage points.

Nested CV summaries combine outer-fold searches and repetitions. Inspect the `Repeat` and `Outer fold` columns in Excel for a more detailed analysis. Do not treat folds from the same split as statistically independent observations.

### Choose an export format

| Format | Best suited for |
|---|---|
| CSV / JSON | Inspecting run records and reanalyzing results in other tools |
| Excel (`.xlsx`) | Comparison tables, settings, and experiment details |
| PNG | Slides and raster illustrations |
| SVG / PDF | Scalable figures for papers and page layouts |

Select the function or result before editing chart titles, axis labels, and colors. Use Zoom to inspect the plot, then open the exported figure to verify labels, units, and the legend. Changing an axis label from “evaluations” to “generations” does not convert the underlying data.

## Database and backups

| Path | Contents | Migration advice |
|---|---|---|
| `experiments.sqlite3` | Experiment records, runs, and database-backed settings | Preserve the database. |
| `datasets/` | Imported data files | Transfer together with the database. |
| `science/algorithms/` | Optimizer code and manifests | Preserve the exact versions of your custom plugins. |
| `science/transfers/` | Transfer plugins | Preserve the versions used in your experiments. |
| `.venv/`, `node_modules/` | Machine-specific dependencies | Recreate on the destination machine. |

EasyMeto creates SQLite storage locally. No database service, username, or password is required. Removing a dataset from the Library list does not physically delete its file or erase previous results.

### Back up with PowerShell

Wait for active runs to finish and **stop the server completely**. Run these commands from the project root:

```powershell
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$backup = "..\EasyMeto-backup-$stamp"
New-Item -ItemType Directory -Path $backup -ErrorAction Stop | Out-Null
Copy-Item -Path '.\experiments.sqlite3*' -Destination $backup
if (Test-Path '.\datasets') {
    Copy-Item '.\datasets' -Destination $backup -Recurse
}
Copy-Item '.\science\algorithms' -Destination $backup -Recurse
Copy-Item '.\science\transfers' -Destination $backup -Recurse
Copy-Item '.\requirements.txt' -Destination $backup
```

### Restore or migrate an installation

1. Install the same application version in a separate directory. Keep the server stopped.
2. Restore the SQLite database and any accompanying sidecar files to the project root. Restore `datasets/` alongside them. Overwriting one database with another does **not** merge their records.
3. Review your custom plugins and restore them to `science/algorithms/` and `science/transfers/`.
4. Start EasyMeto, open a previous experiment in **History**, and verify access to its dataset. Keep the original backup until these checks pass.

The engine saves completed runs, but interrupted experiments do not resume automatically. Excel and CSV exports are not substitutes for a database and dataset backup. Preserve any figures or reports saved outside the project separately.

### Inspect the database without modifying it

For independent analysis, work on a backup and use a read-only connection:

```python
import sqlite3
from contextlib import closing

with closing(sqlite3.connect('file:experiments.sqlite3?mode=ro', uri=True)) as db:
    query = "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name"
    for (name,) in db.execute(query):
        print(name)
```

Keep private datasets, experiment databases, and backups out of public Git repositories. Review exported reports for sensitive file names or metadata before sharing them.

## Development

### Repository layout

```text
EasyMeto/
├── Start-Windows.bat          # Windows bootstrap
├── preview.py                 # Local server and API
├── store.py                   # Persistence and experiment orchestration
├── reports.py                 # Benchmark reports
├── fs_reports.py              # Feature selection reports
├── requirements.txt           # Python dependencies
├── package.json               # Frontend dependencies and scripts
├── science/
│   ├── worker.py              # Algorithm registry, budget, and execution
│   ├── benchmarks.py          # Classical functions and CEC dispatch
│   ├── reference.py           # Library samples and descriptions
│   ├── features.py            # MAT validation and feature selection cost
│   ├── models.py              # Classifiers and data partitions
│   ├── transfer_functions.py  # Transfer registry and binary mappings
│   ├── algorithms/            # Optimizer plugins
│   └── transfers/             # Transfer plugins
├── src/
│   ├── main.tsx               # Experiment UI
│   ├── features.tsx           # Feature selection controls
│   ├── library.tsx            # Reference library
│   ├── tools.tsx              # Shared UI tools
│   ├── style.css
│   └── theme.css
├── public/                    # Static assets
├── dist/                      # Browser build
├── examples/                  # Sample MAT data
├── src-tauri/                 # Inactive desktop scaffolding
├── test_experiment.py
├── test_features.py
└── test_release.py
```

### Build the frontend

After editing `src/`, or if your checkout does not include `dist/`, run the following from the project root:

```bash
node --version
npm --version
npm install
npm run build
```

Then run `python preview.py` in the Python environment. Edit frontend sources in `src/`, not the generated files with hashed names in `dist/assets/`.

### Run the regression tests

Use a development copy separate from your research data. Install the dependencies and activate the virtual environment. On Windows, use `.\.venv\Scripts\Activate.ps1` or replace `python` with the full path to the virtual environment's executable.

```bash
# Full suite
python -m unittest discover -v

# Optimization and scheduling
python -m unittest -v test_experiment

# MAT validation, classifiers, and feature selection
python -m unittest -v test_features

# CEC provider, duplicate names, and exports
python -m unittest -v test_release
```

### Inspect plugin discovery

```bash
python -c "from science.worker import CATALOG, WARNINGS; print(sorted(CATALOG)); print(WARNINGS)"
python -c "from science.transfer_functions import REGISTRY, WARNINGS; print(sorted(REGISTRY)); print(WARNINGS)"
```

If a plugin is missing, start with the registry warnings. Successful optimizer registration only validates initial metadata. Exercise `optimize` in an actual run as well.

### Add a classical objective to the core

An objective function is different from an optimizer plugin. In this release, adding a classical objective requires a core code change. For example, add the following entry to `CLASSICS` in [`science/benchmarks.py`](science/benchmarks.py):

```python
'Quartic Demo': (5.0, lambda x: sum(t ** 4 for t in x)),
```

The first value is the upper bound. The default domain is symmetric, so this example uses `[-5, 5]`. For asymmetric bounds, review the `Problem` constructor and the Library's domain display. The objective must return a finite numeric value.

```python
from science.worker import Problem

p = Problem('Quartic Demo', dimension=2, budget=10)
assert p.evaluate([0.0, 0.0]) == 0.0
assert p.evaluate([1.0, -2.0]) == 17.0
```

Review the reference description and formula in `science/reference.py`, add a regression test to `test_experiment.py`, and verify selection, plots, and exports through the interface. For an entirely new suite, also review suite and dimension validation in `store.py` and the frontend controls.

## Contributing

For scientific changes, explain which assumptions changed and how you tested them. For bug reports, include a small reproducible example, the expected behavior, the actual behavior, and the relevant software versions.

```bash
git switch -c feature/gaussian-walk
# Add the plugin and its tests, then run:
python -m unittest discover -v
git status --short
git add science/algorithms/gaussian_walk/algorithm.py science/algorithms/gaussian_walk/manifest.json
git commit -m "Add Gaussian Walk optimizer plugin"
```

For implementations based on papers, document the reference, version, initialization scheme, boundary handling, stopping rule, and known deviations from the source. Include relevant tests in the pull request. Do not commit virtual environments, personal experiment results, or datasets that you lack permission to distribute.

## Troubleshooting

| Symptom | What to check |
|---|---|
| `python` or `py` is not recognized | Check Python 3.11 and PATH. Reopen the terminal and run `py -3.11 --version` on Windows. |
| `No module named pkg_resources` | In the application environment, run `python -m pip install --force-reinstall --no-deps setuptools==80.9.0`. |
| `opfunu` cannot be imported | Run `python -m pip show opfunu` and install `requirements.txt` using the interpreter that starts EasyMeto. |
| The interface does not open | Check server output, the printed URL, competing server instances, and whether `dist/index.html` exists. |
| Frontend changes are missing | Rebuild after source edits, then refresh with `Ctrl+F5`. |
| An experiment name is already in use | Choose a new name such as `pso-iris-02`, or open the existing experiment in History. |
| A MAT file is rejected | Check the MAT version, variable names, matrix orientation, label counts, and finite values. |
| A CEC dimension is rejected | Check the suite's supported dimensions. For CEC 2019, check the individual function. |
| `Invalid candidate or exhausted budget` | Check vector length, bounds, and `problem.remaining` immediately before `evaluate`. |
| A plugin is missing | Check its path, duplicate IDs, JSON syntax, mapping mode, and registry warnings. Restart the server. |
| CUDA is unavailable | Check the `.venv` interpreter, PyTorch build, and `torch.cuda.is_available()`, or select CPU manually. |
| Experiments are slow | Start with fewer evaluations, repetitions, and folds. Choose a worker count that fits available memory. |
| SQLite reports a locked database | Close extra servers and database editors. Never delete SQLite sidecar files while the database is in use. |

## Reproducibility

A seed alone is not a complete experiment specification. Record the application version, optimizer source and parameters, benchmark ID and bounds, dimension, budget, repetitions, scheduling mode, and dependency versions. For feature selection, also record the dataset version, transfer ID and mode, bounds, `alpha`, classifier settings, split strategy, fold counts, and CPU or GPU device.

```bash
python --version
python -m pip freeze > environment.txt
git rev-parse HEAD
```

The final command applies to Git checkouts. For ZIP installations, record the exact release and patch names. To identify the dataset by content, compute its SHA-256 digest:

```bash
python -c "from pathlib import Path; import hashlib; print(hashlib.sha256(Path('examples/Signal24.mat').read_bytes()).hexdigest())"
```

## References

- Kennedy, J., & Eberhart, R. (1995). [Particle swarm optimization](https://doi.org/10.1109/ICNN.1995.488968). *Proceedings of ICNN’95*, 4, 1942–1948.
- Mirjalili, S., & Lewis, A. (2013). [S-shaped versus V-shaped transfer functions for binary Particle Swarm Optimization](https://doi.org/10.1016/j.swevo.2012.09.002). *Swarm and Evolutionary Computation*, 9, 1–14.
- [Opfunu 1.0.4](https://pypi.org/project/opfunu/1.0.4/) — CEC objective provider used by this release.
- [SciPy `loadmat`](https://docs.scipy.org/doc/scipy/reference/generated/scipy.io.loadmat.html) and [SciPy `savemat`](https://docs.scipy.org/doc/scipy/reference/generated/scipy.io.savemat.html) — reading and writing MATLAB data files.
- [scikit-learn: Nested versus non-nested cross-validation](https://scikit-learn.org/stable/auto_examples/model_selection/plot_nested_cross_validation_iris.html) — evaluating a model selection procedure with an outer validation loop.
- Project documentation: [Plugin guide](PLUGINS.md) · [Feature selection notes](FEATURES.md) · [Design requirements](REQUIREMENTS.md)

### Citing EasyMeto

If you use EasyMeto in a paper or thesis, cite the exact software version and its repository or archived release alongside the original algorithm, benchmark, and dataset references. Complete this template with the actual release details before publication:

```bibtex
@misc{easymeto050,
  title        = {{EasyMeto}: Optimization and Feature Selection Software},
  howpublished = {Computer software, version 0.5.0},
  note         = {Add the repository URL, release date, and commit identifier}
}
```

## License

This distribution does not include a standalone software license. Contact the project owner for permission before redistributing the code or incorporating it into another product. Third-party libraries, plugins, and datasets are subject to their respective licenses.
